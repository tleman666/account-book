import { getStoredUser } from '@/api/request'

export function isAdmin() {
  const user = getStoredUser()
  return user?.role === 'ADMIN'
}
