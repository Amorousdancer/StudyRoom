import { defineStore } from 'pinia'
import { seatApi } from '../api/seat.js'
import { SEAT_STATUS } from '../api/config.js'

export const useSeatStore = defineStore('seat', {
  state: () => ({
    // 座位列表
    seatList: [],
    // 当前选中的座位
    selectedSeat: null,
    // 可用座位列表
    availableSeats: [],
    // 分页信息
    pagination: {
      page: 1,
      size: 10,
      total: 0
    },
    // 座位状态统计
    seatStats: {
      total: 0,
      available: 0,
      reserved: 0,
      occupied: 0,
      disabled: 0,
      utilizationRate: 0
    }
  }),

  getters: {
    // 按状态分组的座位
    seatsByStatus: (state) => {
      const grouped = {
        [SEAT_STATUS.AVAILABLE]: [],
        [SEAT_STATUS.RESERVED]: [],
        [SEAT_STATUS.OCCUPIED]: []
      }
      
      state.seatList.forEach(seat => {
        if (grouped[seat.status] !== undefined) {
          grouped[seat.status].push(seat)
        }
      })
      
      return grouped
    },

    // 按区域分组的座位
    seatsByArea: (state) => {
      const grouped = {}
      state.seatList.forEach(seat => {
        if (!grouped[seat.area]) {
          grouped[seat.area] = []
        }
        grouped[seat.area].push(seat)
      })
      return grouped
    }
  },

  actions: {
    // 获取所有座位
    async getSeats() {
      try {
        const response = await seatApi.getSeats()
        if (response.success) {
          this.seatList = response.data || []
          this.updateSeatStats()
          return response
        }
      } catch (error) {
        console.error('获取座位列表失败:', error)
        throw error
      }
    },

    // 获取座位详情
    async getSeat(id) {
      try {
        const response = await seatApi.getSeat(id)
        if (response.success) {
          this.selectedSeat = response.data
          return response
        }
      } catch (error) {
        console.error('获取座位详情失败:', error)
        throw error
      }
    },

    // 创建座位
    async createSeat(seatData) {
      try {
        const response = await seatApi.createSeat(seatData)
        if (response.success) {
          // 重新获取座位列表
          await this.getSeats()
          return response
        }
      } catch (error) {
        console.error('创建座位失败:', error)
        throw error
      }
    },

    // 更新座位
    async updateSeat(id, seatData) {
      try {
        const response = await seatApi.updateSeat(id, seatData)
        if (response.success) {
          // 更新本地座位列表
          const index = this.seatList.findIndex(seat => seat.id === id)
          if (index !== -1) {
            this.seatList[index] = { ...this.seatList[index], ...seatData }
          }
          this.updateSeatStats()
          return response
        }
      } catch (error) {
        console.error('更新座位失败:', error)
        throw error
      }
    },

    // 删除座位
    async deleteSeat(id) {
      try {
        const response = await seatApi.deleteSeat(id)
        if (response.success) {
          // 从本地列表中移除
          this.seatList = this.seatList.filter(seat => seat.id !== id)
          this.updateSeatStats()
          return response
        }
      } catch (error) {
        console.error('删除座位失败:', error)
        throw error
      }
    },

    // 更新座位状态
    async updateSeatStatus(id, status) {
      try {
        const response = await seatApi.updateSeatStatus(id, status)
        if (response.success) {
          // 更新本地座位状态
          const seat = this.seatList.find(seat => seat.id === id)
          if (seat) {
            seat.status = status
          }
          this.updateSeatStats()
          return response
        }
      } catch (error) {
        console.error('更新座位状态失败:', error)
        throw error
      }
    },

    // 获取可用座位
    async getAvailableSeats() {
      try {
        const response = await seatApi.getSeatsByStatus(SEAT_STATUS.AVAILABLE)
        if (response.success) {
          this.availableSeats = response.data || []
          return response
        }
      } catch (error) {
        console.error('获取可用座位失败:', error)
        throw error
      }
    },

    // 根据区域获取座位
    async getSeatsByArea(area) {
      try {
        const response = await seatApi.getSeatsByArea(area)
        if (response.success) {
          return response
        }
      } catch (error) {
        console.error('根据区域获取座位失败:', error)
        throw error
      }
    },

    // 分页查询座位
    async getSeatsPage(params = {}) {
      try {
        const response = await seatApi.getSeatsPage({
          page: this.pagination.page,
          size: this.pagination.size,
          ...params
        })
        if (response.success) {
          this.seatList = response.data || []
          this.pagination.total = response.total || 0
          this.updateSeatStats()
          return response
        }
      } catch (error) {
        console.error('分页查询座位失败:', error)
        throw error
      }
    },

    // 更新座位统计信息
    updateSeatStats() {
      const stats = {
        total: this.seatList.length,
        available: 0,
        reserved: 0,
        occupied: 0,
        disabled: 0,
        utilizationRate: 0
      }

      this.seatList.forEach(seat => {
        if (seat.isEnabled === 0) {
          stats.disabled++
        } else {
          switch (seat.status) {
            case SEAT_STATUS.AVAILABLE:
              stats.available++
              break
            case SEAT_STATUS.RESERVED:
              stats.reserved++
              break
            case SEAT_STATUS.OCCUPIED:
              stats.occupied++
              break
          }
        }
      })

      // 计算利用率
      const enabledSeats = stats.total - stats.disabled
      if (enabledSeats > 0) {
        stats.utilizationRate = ((stats.reserved + stats.occupied) / enabledSeats * 100).toFixed(1)
      }

      this.seatStats = stats
    },

    // 设置选中的座位
    setSelectedSeat(seat) {
      this.selectedSeat = seat
    },

    // 设置分页
    setPagination(page, size) {
      this.pagination.page = page
      this.pagination.size = size
    }
  }
})
