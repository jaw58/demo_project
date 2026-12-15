<template>
  <div class="container">
    <h1>Hello World</h1>

    <button @click="goBack">Back to Login</button>
    <button @click="openCourseApi">Open Course API</button>
    <button @click="gotoEnrollment" class="btn-primary">MY ENROLLMENTS</button>
    <button @click="fetchCourses" :disabled="loading">
    

      {{ loading ? 'Loading...' : 'Load Courses' }}
    </button>

    <!-- Error message -->
    <p v-if="statusMessage" class="status">{{ statusMessage }}</p>

    <!-- Heading only appears after Load Courses is clicked -->
    <h2 v-if="hasSearched">Course List</h2>

    <!-- Course Table -->
    <table v-if="courses.length > 0" class="course-table">
      <thead>
        <tr>
          <th>ID</th>
          <th>Course Code</th>
          <th>Course Title</th>
        </tr>
      </thead>
      <tbody>
        <tr v-for="course in courses" :key="course.id">
          <td>{{ course.id }}</td>
          <td>{{ course.code }}</td>
          <td>{{ course.title }}</td>
        </tr>
      </tbody>
    </table>

    <!-- Empty State -->
    <div v-else-if="hasSearched">
      <p>No courses found in the database.</p>
    </div>

    <!-- Initial State -->
    <div v-else>
      <p>Click the button to load courses.</p>
    </div>
  </div>
</template>

<script setup>
import { useRouter } from 'vue-router'
import { ref } from 'vue'

const router = useRouter()

//FINAL : GO TO ENROLMENT PAGE NOW
const gotoEnrollment = () => {
  router.push('/enrollment')
}

// Reactive state variables
const courses = ref([])
const loading = ref(false)
const statusMessage = ref('')
const hasSearched = ref(false)

const goBack = () => {
  localStorage.clear()
  router.push('/')
}

const openCourseApi = () => {
  window.open('http://localhost:8080/api/courses', '_blank')
}

const fetchCourses = async () => {
  loading.value = true
  statusMessage.value = ''
  try {
    const response = await fetch('http://localhost:8080/api/courses')

    if (response.status === 204) {
      courses.value = []
      hasSearched.value = true
      return
    }
    if (!response.ok) {
      throw new Error(`HTTP error! Status: ${response.status}`)
    }

    courses.value = await response.json()
    hasSearched.value = true
  } catch (error) {
    console.error('Error fetching courses:', error)
    courses.value = []
    hasSearched.value = false
    statusMessage.value = 'Failed to load courses. Please check if the backend is running.'
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.container {
  margin: 20px;
  font-family: Arial, Helvetica, sans-serif;
}

.course-table {
  width: 100%;
  border-collapse: collapse;
  margin-top: 15px;
  border-radius: 8px;
  overflow: hidden;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.12);
}

.course-table th,
.course-table td {
  padding: 12px 16px;
  text-align: left;
  border-bottom: 1px solid #e5e7eb;
}

.course-table th {
  background-color: #1f4e79;
  color: #ffffff;
  text-transform: uppercase;
  font-size: 0.85rem;
  letter-spacing: 0.05em;
}

.course-table tbody tr:nth-child(even) {
  background-color: #f4f8fb;
}

.course-table tbody tr:hover {
  background-color: #dbeafe;
}

.status {
  color: #b91c1c;
  margin-top: 15px;
}

button {
  margin-top: 15px;
  margin-right: 8px;
  padding: 8px 16px;
  cursor: pointer;
}

button:disabled {
  cursor: not-allowed;
  opacity: 0.6;
}
</style>