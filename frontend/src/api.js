import axios from 'axios'

const BASE = 'http://localhost'

export const api = {
  // Flag Service
  getFlags:       () => axios.get(`${BASE}/api/flags`),
  getFlag:        (key) => axios.get(`${BASE}/api/flags/${key}`),
  createFlag:     (data) => axios.post(`${BASE}/api/flags`, data),
  updateFlag:     (key, data) => axios.put(`${BASE}/api/flags/${key}`, data),
  toggleFlag:     (key) => axios.patch(`${BASE}/api/flags/${key}/toggle`),
  deleteFlag:     (key) => axios.delete(`${BASE}/api/flags/${key}`),

  // Rollout Service
  evaluate:       (flagKey, userId) =>
    axios.post(`${BASE}/api/rollout/evaluate`, { flagKey, userId }),

  // Analytics Service
  getAnalyticsSummary: () => axios.get(`${BASE}/api/analytics/summary`),
  getAllFlagStats:      () => axios.get(`${BASE}/api/analytics/flags`),
  getFlagStats:        (key) => axios.get(`${BASE}/api/analytics/flags/${key}`),
  getTopFlags:         (limit = 5) => axios.get(`${BASE}/api/analytics/top?limit=${limit}`),

  // Notification Service
  getNotifications:    () => axios.get(`${BASE}/api/notifications`),
  getUnread:           () => axios.get(`${BASE}/api/notifications/unread`),
  getNotifSummary:     () => axios.get(`${BASE}/api/notifications/summary`),
  markRead:            (id) => axios.patch(`${BASE}/api/notifications/${id}/read`),
  markAllRead:         () => axios.patch(`${BASE}/api/notifications/read-all`),
}
