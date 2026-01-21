import axios from 'axios';

const API_URL = 'http://localhost:8081/api';

const api = axios.create({
  baseURL: API_URL,
  withCredentials: true,
  headers: {
    'Content-Type': 'application/json',
  }
});

api.interceptors.response.use(
  (response) => response,
  (error) => {
    if (error.response && error.response.status === 401) {
      // Optional: redirect to login if not already there
      // window.location.href = '/login';
    }
    return Promise.reject(error);
  }
);

export const authService = {
  login: (email, password) => api.post('/auth/login', { email, password }).then(res => res.data),
  getCurrentUser: () => api.get('/auth/me').then(res => res.data),
  logout: () => api.post('/auth/logout').then(res => res.data)
};

export const trainerService = {
  getProfile: () => api.get('/trainer/profile').then(res => res.data),
  getCourses: () => api.get('/trainer/courses').then(res => res.data),
  getCourseEnrollments: (courseId) => api.get(`/trainer/courses/${courseId}/enrollments`).then(res => res.data),
  getAllSuccessRates: () => api.get('/trainer/courses/stats/success-rates').then(res => res.data),
  getSuccessRate: (courseId) => api.get(`/trainer/courses/${courseId}/stats/success-rate`).then(res => res.data),
  submitGrade: (enrollmentId, value, remark) => {
    return api.post(`/trainer/enrollments/${enrollmentId}/grade`, { value, remark }).then(res => res.data);
  }
};

export const studentService = {
  getProfile: () => api.get('/student/profile').then(res => res.data),
  getCourses: () => api.get('/student/courses').then(res => res.data),
  getEnrollments: () => api.get('/student/enrollments').then(res => res.data),
  getSchedule: () => api.get('/student/schedule').then(res => res.data),
  enrollInCourse: (courseId) => api.post(`/student/courses/${courseId}/enroll`).then(res => res.data),
  getGPA: () => api.get('/student/stats/gpa').then(res => res.data),
  downloadReport: () => api.get('/student/report', { responseType: 'blob' }).then(res => res.data),
};

export default api;
