<template>
  <component :is="dashComponent" />
</template>

<script setup>
import { computed } from "vue"
import { useUserStore } from "../../store/user"
import AdminDashboard from "./AdminDashboard.vue"
import TeacherDashboard from "./TeacherDashboard.vue"
import StudentDashboard from "./StudentDashboard.vue"

const userStore = useUserStore()

const dashComponent = computed(() => {
  const role = userStore.role
  if (role === "admin") return AdminDashboard
  if (role === "teacher") return TeacherDashboard
  return StudentDashboard
})
</script>
