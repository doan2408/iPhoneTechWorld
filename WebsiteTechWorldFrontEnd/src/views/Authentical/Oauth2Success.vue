<script setup>
import { onMounted } from 'vue';
import { useRouter } from 'vue-router';
import LoginService from '@/services/login.js';

const router = useRouter();

onMounted(() => {
  const params = new URLSearchParams(window.location.search);
  const accessToken = params.get('accessToken');
  const refreshToken = params.get('refreshToken');

  if (accessToken && refreshToken) {
    localStorage.setItem('accessToken', accessToken);
    localStorage.setItem('refreshToken', refreshToken);

    // Optional: Gọi API lấy thông tin người dùng
    LoginService.getCurrentUser()
      .then((user) => {
        console.log('✅ Logged in user:', user);
        router.push('/'); // Chuyển về trang chính
      })
      .catch(() => {
        router.push('/login');
      });
  } else {
    router.push('/login');
  }
});
</script>
