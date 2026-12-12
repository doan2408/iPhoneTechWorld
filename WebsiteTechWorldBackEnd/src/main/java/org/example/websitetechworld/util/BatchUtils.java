package org.example.websitetechworld.util;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Utility class xử lý Batch Fetching và gom nhóm Map để triệt tiêu N+1 queries.
 *
 * <p><b>Đặc tính cốt lõi:</b></p>
 * <ul>
 *   <li>Tự động chia batch <= 500 để bảo vệ trước giới hạn 1000 của Oracle DB (ORA-01795).</li>
 *   <li>Tự động dedup và lọc null danh sách ID trước khi query.</li>
 *   <li>Hỗ trợ trọn gói: One-to-Many (1-N), Many-to-Many (N-M), Many-to-One (N-1), One-to-One (1-1).</li>
 * </ul>
 */
public final class BatchUtils {

    /**
     * Ngưỡng batch mặc định an toàn cho Oracle DB (giới hạn cứng của Oracle là 1000 trong mệnh đề IN).
     */
    public static final int DEFAULT_BATCH_SIZE = 500;

    private BatchUtils() {
        // Utility class - không khởi tạo
    }

    // =========================================================================
    // 1. ONE-TO-MANY (1-N) – Trả về Map<ParentID, List<Child>>
    // =========================================================================
    /**
     * Dùng cho quan hệ 1-N (Ví dụ: 1 SanPham -> nhiều SanPhamChiTiet/HinhAnh).
     *
     * @param parentIds          Danh sách ID cha
     * @param fetchFn            Hàm repository nhận batch parentIds -> trả về List<Child>
     * @param parentIdExtractor  Hàm lấy ID cha từ đối tượng con
     * @param <Child>            Kiểu đối tượng con
     * @param <ParentID>         Kiểu ID cha
     * @return Map<ParentID, List<Child>>
     */
    public static <Child, ParentID> Map<ParentID, List<Child>> batchFetchGrouped(
            Collection<ParentID> parentIds,
            Function<List<ParentID>, List<Child>> fetchFn,
            Function<Child, ParentID> parentIdExtractor
    ) {
        return batchFetchGrouped(parentIds, DEFAULT_BATCH_SIZE, fetchFn, parentIdExtractor);
    }

    public static <Child, ParentID> Map<ParentID, List<Child>> batchFetchGrouped(
            Collection<ParentID> parentIds,
            int batchSize,
            Function<List<ParentID>, List<Child>> fetchFn,
            Function<Child, ParentID> parentIdExtractor
    ) {
        List<ParentID> cleanIds = dedup(parentIds);
        if (cleanIds.isEmpty()) return Collections.emptyMap();

        List<Child> allChildren = batchFetch(cleanIds, batchSize, fetchFn);
        return allChildren.stream()
                .filter(Objects::nonNull)
                .collect(Collectors.groupingBy(parentIdExtractor));
    }

    public static <Child, ParentID, V> Map<ParentID, List<V>> batchFetchGrouped(
            Collection<ParentID> parentIds,
            Function<List<ParentID>, List<Child>> fetchFn,
            Function<Child, ParentID> parentIdExtractor,
            Function<Child, V> valueMapper
    ) {
        return batchFetchManyToMany(parentIds, DEFAULT_BATCH_SIZE, fetchFn, parentIdExtractor, valueMapper);
    }

    public static <Child, ParentID, V> Map<ParentID, List<V>> batchFetchGrouped(
            Collection<ParentID> parentIds,
            int batchSize,
            Function<List<ParentID>, List<Child>> fetchFn,
            Function<Child, ParentID> parentIdExtractor,
            Function<Child, V> valueMapper
    ) {
        return batchFetchManyToMany(parentIds, batchSize, fetchFn, parentIdExtractor, valueMapper);
    }

    // =========================================================================
    // 2. MANY-TO-MANY (N-M) qua Bảng trung gian – Trả về Map<ParentID, List<TargetEntity>>
    // =========================================================================
    /**
     * Dùng cho N-M có bảng trung gian:
     * Ví dụ: ModelSanPham (Cha) <-> ModelCameraSau (Trung gian) <-> CameraSau (Đích)
     *
     * @param parentIds          Danh sách ID cha
     * @param fetchJoinEntityFn  Hàm query lấy danh sách entity trung gian theo batch ID cha
     * @param parentIdExtractor  Hàm lấy ID cha từ entity trung gian (e.g. mcs -> mcs.getIdModel().getId())
     * @param targetExtractor    Hàm lấy Entity đích từ entity trung gian (e.g. ModelCameraSau::getIdCameraSau)
     * @param <JoinEntity>       Kiểu bảng trung gian
     * @param <TargetEntity>     Kiểu đối tượng đích
     * @param <ParentID>         Kiểu ID cha
     * @return Map<ParentID, List<TargetEntity>>
     */
    public static <JoinEntity, TargetEntity, ParentID> Map<ParentID, List<TargetEntity>> batchFetchManyToMany(
            Collection<ParentID> parentIds,
            Function<List<ParentID>, List<JoinEntity>> fetchJoinEntityFn,
            Function<JoinEntity, ParentID> parentIdExtractor,
            Function<JoinEntity, TargetEntity> targetExtractor
    ) {
        return batchFetchManyToMany(parentIds, DEFAULT_BATCH_SIZE, fetchJoinEntityFn, parentIdExtractor, targetExtractor);
    }

    public static <JoinEntity, TargetEntity, ParentID> Map<ParentID, List<TargetEntity>> batchFetchManyToMany(
            Collection<ParentID> parentIds,
            int batchSize,
            Function<List<ParentID>, List<JoinEntity>> fetchJoinEntityFn,
            Function<JoinEntity, ParentID> parentIdExtractor,
            Function<JoinEntity, TargetEntity> targetExtractor
    ) {
        List<ParentID> cleanIds = dedup(parentIds);
        if (cleanIds.isEmpty()) return Collections.emptyMap();

        List<JoinEntity> joinList = batchFetch(cleanIds, batchSize, fetchJoinEntityFn);
        return joinList.stream()
                .filter(Objects::nonNull)
                .collect(Collectors.groupingBy(
                        parentIdExtractor,
                        Collectors.mapping(targetExtractor, Collectors.toList())
                ));
    }

    // =========================================================================
    // 3. MANY-TO-MANY qua Tuples [ParentID, TargetEntity]
    // =========================================================================
    /**
     * Dùng khi query JPQL trả về List<Object[]>: Object[0] = ParentID, Object[1] = TargetEntity.
     */
    @SuppressWarnings("unchecked")
    public static <TargetEntity, ParentID> Map<ParentID, List<TargetEntity>> batchFetchTuples(
            Collection<ParentID> parentIds,
            Function<List<ParentID>, List<Object[]>> fetchTupleFn
    ) {
        return batchFetchTuples(parentIds, DEFAULT_BATCH_SIZE, fetchTupleFn);
    }

    @SuppressWarnings("unchecked")
    public static <TargetEntity, ParentID> Map<ParentID, List<TargetEntity>> batchFetchTuples(
            Collection<ParentID> parentIds,
            int batchSize,
            Function<List<ParentID>, List<Object[]>> fetchTupleFn
    ) {
        List<ParentID> cleanIds = dedup(parentIds);
        if (cleanIds.isEmpty()) return Collections.emptyMap();

        List<Object[]> tuples = batchFetch(cleanIds, batchSize, fetchTupleFn);
        Map<ParentID, List<TargetEntity>> resultMap = new HashMap<>();
        for (Object[] tuple : tuples) {
            if (tuple != null && tuple.length >= 2 && tuple[0] != null && tuple[1] != null) {
                ParentID parentId = (ParentID) tuple[0];
                TargetEntity target = (TargetEntity) tuple[1];
                resultMap.computeIfAbsent(parentId, k -> new ArrayList<>()).add(target);
            }
        }
        return resultMap;
    }

    // =========================================================================
    // 4. ONE-TO-ONE / MANY-TO-ONE (N-1) – Trả về Map<ID, Entity> để lookup O(1)
    // =========================================================================
    /**
     * Fetch entities theo batch và trả về {@code Map<ID, T>} để lookup O(1).
     */
    public static <T, ID> Map<ID, T> batchFetchAsMap(
            Collection<ID> ids,
            Function<List<ID>, List<T>> fetchFn,
            Function<T, ID> keyExtractor
    ) {
        return batchFetchAsMap(ids, DEFAULT_BATCH_SIZE, fetchFn, keyExtractor);
    }

    public static <T, ID> Map<ID, T> batchFetchAsMap(
            Collection<ID> ids,
            int batchSize,
            Function<List<ID>, List<T>> fetchFn,
            Function<T, ID> keyExtractor
    ) {
        List<ID> cleanIds = dedup(ids);
        if (cleanIds.isEmpty()) return Collections.emptyMap();

        List<T> all = batchFetch(cleanIds, batchSize, fetchFn);
        return all.stream()
                .filter(Objects::nonNull)
                .collect(Collectors.toMap(keyExtractor, Function.identity(), (a, b) -> a));
    }

    // =========================================================================
    // 5. CORE BATCH PARTITIONER (< 1000 cho Oracle DB)
    // =========================================================================
    /**
     * Chia danh sách {@code ids} thành các batch nhỏ, gọi {@code fetchFn} và gộp kết quả.
     */
    public static <T, ID> List<T> batchFetch(
            List<ID> ids,
            Function<List<ID>, List<T>> fetchFn
    ) {
        return batchFetch(ids, DEFAULT_BATCH_SIZE, fetchFn);
    }

    public static <T, ID> List<T> batchFetch(
            List<ID> ids,
            int batchSize,
            Function<List<ID>, List<T>> fetchFn
    ) {
        if (ids == null || ids.isEmpty()) return Collections.emptyList();
        int safeBatchSize = Math.min(Math.max(batchSize, 1), 999);

        List<T> result = new ArrayList<>();
        int size = ids.size();
        for (int i = 0; i < size; i += safeBatchSize) {
            int end = Math.min(i + safeBatchSize, size);
            List<ID> subList = ids.subList(i, end);

            List<T> fetched = fetchFn.apply(subList);
            if (fetched != null && !fetched.isEmpty()) {
                result.addAll(fetched);
            }
        }
        return result;
    }

    /**
     * Lọc trùng lặp và loại bỏ giá trị null trong collection ID.
     */
    public static <ID> List<ID> dedup(Collection<ID> ids) {
        if (ids == null || ids.isEmpty()) return Collections.emptyList();
        return ids.stream()
                .filter(Objects::nonNull)
                .distinct()
                .collect(Collectors.toList());
    }

    /**
     * Chia 1 danh sách thành nhiều sub-list thủ công.
     */
    public static <T> List<List<T>> partition(List<T> list, int batchSize) {
        if (list == null || list.isEmpty()) return Collections.emptyList();
        int safeSize = Math.max(batchSize, 1);
        List<List<T>> partitions = new ArrayList<>();
        int size = list.size();
        for (int i = 0; i < size; i += safeSize) {
            partitions.add(new ArrayList<>(list.subList(i, Math.min(i + safeSize, size))));
        }
        return partitions;
    }
}
