import apiClient from '@/shared/services/http'
import { API_PATHS } from '@/shared/constants/api'

export const userService = {
  /** GET /api/user/current */
  async getCurrentUser() {
    const { data } = await apiClient.get(API_PATHS.USER.CURRENT)
    return data.data // { id, name, email }
  },
}
