package org.example.websitetechworld.Repository;

import org.example.websitetechworld.Entity.ModelCameraSau;
import org.example.websitetechworld.Entity.ModelCameraSauKey;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;

public interface ModelCameraSauRepository extends JpaRepository<ModelCameraSau, ModelCameraSauKey> {

    @Query("SELECT mcs FROM ModelCameraSau mcs JOIN FETCH mcs.cameraSau WHERE mcs.model.id IN :modelIds")
    List<ModelCameraSau> findByModelIdIn(@Param("modelIds") Collection<Integer> modelIds);
}
