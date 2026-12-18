// Mock Authentication tập trung tại 1 file (Lab 05 — Giai đoạn 1).
// Chỉ phục vụ phát triển & kiểm thử nghiệp vụ local; sẽ thay bằng Auth Service + JWT ở Lab sau.

export const MOCK_USERS = [
  { id: 1, username: 'admin', fullName: 'Quản trị viên ATL', role: 'ADMIN' },
  { id: 2, username: 'dispatcher', fullName: 'Điều phối viên kho HCM', role: 'DISPATCHER' },
  { id: 3, username: 'driver', fullName: 'Tài xế giao nhận (Demo)', role: 'DRIVER' },
]

let currentMockUser = MOCK_USERS[0]

export function getCurrentUser() {
  return currentMockUser
}

export function switchMockUser(username) {
  const found = MOCK_USERS.find((u) => u.username === username)
  if (found) {
    currentMockUser = found
    window.dispatchEvent(new CustomEvent('atl-mock-user-changed', { detail: found }))
  }
  return currentMockUser
}
