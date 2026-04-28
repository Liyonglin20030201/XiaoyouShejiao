<template>
  <div class="map-container">
    <el-card shadow="never">
      <template #header>
        <div class="map-header">
          <span class="map-title">校友地图</span>
          <div class="map-controls">
            <el-select 
              v-model="searchRadius" 
              placeholder="搜索范围" 
              size="small" 
              style="width: 120px"
              @change="loadNearbyAlumni"
            >
              <el-option label="5公里内" :value="5" />
              <el-option label="10公里内" :value="10" />
              <el-option label="20公里内" :value="20" />
              <el-option label="50公里内" :value="50" />
            </el-select>
            <el-button type="primary" size="small" @click="refreshLocation">
              <el-icon><Refresh /></el-icon>
              刷新位置
            </el-button>
            <el-button type="success" size="small" @click="goToMyLocation">
              <el-icon><Location /></el-icon>
              我的位置
            </el-button>
          </div>
        </div>
      </template>

      <div class="map-content">
        <div class="map-wrapper">
          <div ref="mapContainer" class="map-box"></div>
          
          <div class="map-info-panel" v-if="selectedAlumni">
            <div class="info-header">
              <el-avatar :size="48" :src="selectedAlumni.avatar">
                <el-icon><User /></el-icon>
              </el-avatar>
              <div class="info-basic">
                <div class="info-name">
                  {{ selectedAlumni.realName || selectedAlumni.username }}
                  <el-tag v-if="selectedAlumni.isVerified === 1" type="success" size="small">认证</el-tag>
                </div>
                <div class="info-distance" v-if="selectedAlumni.distance != null">
                  距离: {{ formatDistance(selectedAlumni.distance) }}
                </div>
              </div>
            </div>
            <div class="info-detail">
              <div v-if="selectedAlumni.major || selectedAlumni.department" class="info-item">
                <el-icon><OfficeBuilding /></el-icon>
                <span>
                  {{ selectedAlumni.department || '' }}
                  {{ selectedAlumni.department && selectedAlumni.major ? ' - ' : '' }}
                  {{ selectedAlumni.major || '' }}
                </span>
              </div>
              <div v-if="selectedAlumni.graduateYear" class="info-item">
                <el-icon><Calendar /></el-icon>
                <span>{{ selectedAlumni.graduateYear }}届毕业</span>
              </div>
              <div v-if="selectedAlumni.company || selectedAlumni.position" class="info-item">
                <el-icon><Briefcase /></el-icon>
                <span>
                  {{ selectedAlumni.company || '' }}
                  {{ selectedAlumni.company && selectedAlumni.position ? ' - ' : '' }}
                  {{ selectedAlumni.position || '' }}
                </span>
              </div>
              <div v-if="selectedAlumni.currentCity" class="info-item">
                <el-icon><Location /></el-icon>
                <span>所在城市: {{ selectedAlumni.currentCity }}</span>
              </div>
              <div v-if="selectedAlumni.bio" class="info-item">
                <el-icon><Document /></el-icon>
                <span>{{ selectedAlumni.bio }}</span>
              </div>
            </div>
            <div class="info-actions">
              <el-button type="primary" size="small" @click="startChat(selectedAlumni)">
                <el-icon><ChatDotRound /></el-icon>
                发送消息
              </el-button>
              <el-button size="small" @click="viewProfile(selectedAlumni)">
                <el-icon><User /></el-icon>
                查看资料
              </el-button>
            </div>
          </div>
          
          <div class="map-empty" v-else-if="mapReady && nearbyAlumni.length === 0">
            <el-empty description="附近暂无校友" />
          </div>
        </div>

        <div class="alumni-list">
          <div class="list-header">
            <span class="list-title">附近校友</span>
            <span class="list-count">({{ nearbyAlumni.length }}人)</span>
          </div>
          <div 
            v-for="alumni in nearbyAlumni" 
            :key="alumni.userId"
            class="alumni-item"
            :class="{ active: selectedAlumni?.userId === alumni.userId }"
            @click="selectAlumni(alumni)"
          >
            <el-avatar :size="40" :src="alumni.avatar">
              <el-icon><User /></el-icon>
            </el-avatar>
            <div class="alumni-info">
              <div class="alumni-name">
                {{ alumni.realName || alumni.username }}
                <el-tag v-if="alumni.isVerified === 1" type="success" size="small">认证</el-tag>
              </div>
              <div class="alumni-detail">
                <span v-if="alumni.distance != null" class="distance">
                  {{ formatDistance(alumni.distance) }}
                </span>
                <span v-if="alumni.major" class="major">{{ alumni.major }}</span>
                <span v-if="alumni.company" class="company">{{ alumni.company }}</span>
              </div>
            </div>
          </div>
          <div v-if="nearbyAlumni.length === 0" class="empty-list">
            <el-empty description="附近暂无校友" :image-size="60" />
          </div>
        </div>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted, computed } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getNearbyAlumni, updateLocation } from '@/api/location'
import { startPrivateMessage } from '@/api/message'

const router = useRouter()

const mapContainer = ref(null)
const mapReady = ref(false)
const searchRadius = ref(10)
const nearbyAlumni = ref([])
const selectedAlumni = ref(null)
const currentLocation = ref({
  longitude: 116.397428,
  latitude: 39.90923
})

const mapInstance = ref(null)
const markers = ref([])
const myMarker = ref(null)

const loadNearbyAlumni = async () => {
  try {
    const res = await getNearbyAlumni(
      currentLocation.value.longitude,
      currentLocation.value.latitude,
      searchRadius.value,
      100
    )
    nearbyAlumni.value = res.data || []
    updateMarkers()
  } catch (error) {
    console.error('获取附近校友失败:', error)
    ElMessage.error('获取附近校友失败')
  }
}

const refreshLocation = () => {
  if (navigator.geolocation) {
    navigator.geolocation.getCurrentPosition(
      async (position) => {
        currentLocation.value = {
          longitude: position.coords.longitude,
          latitude: position.coords.latitude
        }
        
        try {
          await updateLocation({
            longitude: currentLocation.value.longitude,
            latitude: currentLocation.value.latitude
          })
        } catch (e) {
          console.error('更新位置失败:', e)
        }
        
        if (mapReady.value) {
          updateMapCenter()
        }
        await loadNearbyAlumni()
        ElMessage.success('位置已更新')
      },
      (error) => {
        console.error('获取地理位置失败:', error)
        ElMessage.warning('无法获取您的位置，请检查浏览器定位权限')
      },
      {
        enableHighAccuracy: true,
        timeout: 10000,
        maximumAge: 0
      }
    )
  } else {
    ElMessage.warning('您的浏览器不支持地理定位')
  }
}

const goToMyLocation = () => {
  if (mapReady.value && mapInstance.value) {
    updateMapCenter()
  }
}

const updateMapCenter = () => {
  if (mapInstance.value) {
    mapInstance.value.setCenter([currentLocation.value.longitude, currentLocation.value.latitude])
    mapInstance.value.setZoom(13)
  }
}

const updateMarkers = () => {
  if (!mapReady.value || !mapInstance.value) return
  
  markers.value.forEach(marker => {
    mapInstance.value.removeLayer(marker)
  })
  markers.value = []
  
  nearbyAlumni.value.forEach((alumni, index) => {
    if (alumni.longitude && alumni.latitude) {
      const marker = createMarker(alumni)
      marker.addTo(mapInstance.value)
      markers.value.push(marker)
    }
  })
}

const createMarker = (alumni) => {
  if (!window.L) return null
  
  const icon = window.L.divIcon({
    className: 'custom-marker',
    html: `
      <div class="marker-wrapper">
        <img src="${alumni.avatar || '/default-avatar.png'}" 
             alt="${alumni.realName || alumni.username}"
             class="marker-avatar"
             onerror="this.src='data:image/svg+xml,%3Csvg xmlns=%22http://www.w3.org/2000/svg%22 viewBox=%220 0 24 24%22%3E%3Cpath fill=%22%23fff%22 d=%22M12 12c2.21 0 4-1.79 4-4s-1.79-4-4-4-4 1.79-4 4 1.79 4 4 4zm0 2c-2.67 0-8 1.34-8 4v2h16v-2c0-2.66-5.33-4-8-4z%22/%3E%3C/svg%3E'"
        />
        ${alumni.isVerified === 1 ? '<span class="verified-badge">✓</span>' : ''}
      </div>
    `,
    iconSize: [40, 40],
    iconAnchor: [20, 40]
  })
  
  const marker = window.L.marker([alumni.latitude, alumni.longitude], { icon })
  marker.on('click', () => selectAlumni(alumni))
  
  return marker
}

const selectAlumni = (alumni) => {
  selectedAlumni.value = alumni
  if (mapInstance.value && alumni.longitude && alumni.latitude) {
    mapInstance.value.setView([alumni.latitude, alumni.longitude], 15)
  }
}

const formatDistance = (distance) => {
  if (distance == null) return ''
  if (distance < 1) {
    return `${Math.round(distance * 1000)}米`
  }
  return `${distance.toFixed(2)}公里`
}

const startChat = async (alumni) => {
  try {
    await startPrivateMessage(alumni.userId)
    router.push('/messages')
  } catch (error) {
    console.error('发起会话失败:', error)
    ElMessage.error('发起会话失败')
  }
}

const viewProfile = (alumni) => {
  router.push(`/profile/${alumni.userId}`)
}

const initMap = () => {
  if (!window.L || !mapContainer.value) return
  
  mapInstance.value = window.L.map(mapContainer.value, {
    zoomControl: true,
    attributionControl: true
  }).setView([currentLocation.value.latitude, currentLocation.value.longitude], 13)
  
  window.L.tileLayer('https://tile.openstreetmap.org/{z}/{x}/{y}.png', {
    attribution: '&copy; OpenStreetMap contributors',
    maxZoom: 19
  }).addTo(mapInstance.value)
  
  if (navigator.geolocation) {
    navigator.geolocation.getCurrentPosition(
      (position) => {
        currentLocation.value = {
          longitude: position.coords.longitude,
          latitude: position.coords.latitude
        }
        mapInstance.value.setView([currentLocation.value.latitude, currentLocation.value.longitude], 13)
        
        const myIcon = window.L.divIcon({
          className: 'my-marker',
          html: `
            <div class="my-marker-wrapper">
              <div class="my-marker-dot"></div>
            </div>
          `,
          iconSize: [20, 20],
          iconAnchor: [10, 10]
        })
        
        myMarker.value = window.L.marker(
          [currentLocation.value.latitude, currentLocation.value.longitude], 
          { icon: myIcon }
        ).addTo(mapInstance.value)
      }
    )
  }
  
  mapReady.value = true
  loadNearbyAlumni()
}

const loadLeafletScript = () => {
  return new Promise((resolve) => {
    if (window.L) {
      resolve()
      return
    }
    
    const cssLink = document.createElement('link')
    cssLink.rel = 'stylesheet'
    cssLink.href = 'https://unpkg.com/leaflet@1.9.4/dist/leaflet.css'
    document.head.appendChild(cssLink)
    
    const script = document.createElement('script')
    script.src = 'https://unpkg.com/leaflet@1.9.4/dist/leaflet.js'
    script.onload = resolve
    document.head.appendChild(script)
  })
}

onMounted(async () => {
  await loadLeafletScript()
  initMap()
})

onUnmounted(() => {
  if (mapInstance.value) {
    mapInstance.value.remove()
    mapInstance.value = null
  }
})
</script>

<style lang="scss" scoped>
.map-container {
  .map-header {
    display: flex;
    justify-content: space-between;
    align-items: center;

    .map-title {
      font-size: 18px;
      font-weight: bold;
      color: #303133;
    }

    .map-controls {
      display: flex;
      gap: 12px;
    }
  }

  .map-content {
    display: flex;
    gap: 20px;
    height: calc(100vh - 200px);
    min-height: 500px;
  }

  .map-wrapper {
    flex: 1;
    position: relative;
    border-radius: 8px;
    overflow: hidden;
    border: 1px solid #e4e7ed;

    .map-box {
      width: 100%;
      height: 100%;
    }

    .map-empty {
      position: absolute;
      top: 50%;
      left: 50%;
      transform: translate(-50%, -50%);
    }

    .map-info-panel {
      position: absolute;
      top: 20px;
      right: 20px;
      width: 300px;
      background: #fff;
      border-radius: 8px;
      box-shadow: 0 2px 12px rgba(0, 0, 0, 0.15);
      padding: 16px;
      z-index: 1000;

      .info-header {
        display: flex;
        align-items: center;
        margin-bottom: 16px;
        padding-bottom: 16px;
        border-bottom: 1px solid #ebeef5;

        .info-basic {
          margin-left: 12px;
          flex: 1;

          .info-name {
            font-size: 16px;
            font-weight: bold;
            color: #303133;

            .el-tag {
              margin-left: 8px;
            }
          }

          .info-distance {
            font-size: 13px;
            color: #909399;
            margin-top: 4px;
          }
        }
      }

      .info-detail {
        margin-bottom: 16px;

        .info-item {
          display: flex;
          align-items: flex-start;
          gap: 8px;
          font-size: 13px;
          color: #606266;
          margin-bottom: 8px;

          .el-icon {
            flex-shrink: 0;
            margin-top: 2px;
          }
        }
      }

      .info-actions {
        display: flex;
        gap: 8px;
      }
    }
  }

  .alumni-list {
    width: 280px;
    border: 1px solid #e4e7ed;
    border-radius: 8px;
    overflow: hidden;
    display: flex;
    flex-direction: column;

    .list-header {
      padding: 12px 16px;
      background: #fafafa;
      border-bottom: 1px solid #e4e7ed;

      .list-title {
        font-weight: bold;
        color: #303133;
      }

      .list-count {
        font-size: 12px;
        color: #909399;
        margin-left: 4px;
      }
    }

    .empty-list {
      flex: 1;
      display: flex;
      align-items: center;
      justify-content: center;
    }

    .alumni-item {
      display: flex;
      align-items: center;
      padding: 12px 16px;
      cursor: pointer;
      border-bottom: 1px solid #f0f0f0;
      transition: background-color 0.2s;

      &:hover {
        background-color: #f5f7fa;
      }

      &.active {
        background-color: #ecf5ff;
        border-left: 3px solid #409eff;
      }

      .alumni-info {
        flex: 1;
        margin-left: 12px;
        overflow: hidden;

        .alumni-name {
          font-size: 14px;
          font-weight: bold;
          color: #303133;
          white-space: nowrap;
          overflow: hidden;
          text-overflow: ellipsis;

          .el-tag {
            margin-left: 4px;
          }
        }

        .alumni-detail {
          font-size: 12px;
          color: #909399;
          margin-top: 4px;
          white-space: nowrap;
          overflow: hidden;
          text-overflow: ellipsis;

          .distance {
            color: #409eff;
            margin-right: 8px;
          }

          .major, .company {
            margin-right: 4px;
          }
        }
      }
    }
  }
}

:deep(.custom-marker) {
  background: none !important;
  border: none !important;

  .marker-wrapper {
    position: relative;
    width: 40px;
    height: 40px;

    .marker-avatar {
      width: 36px;
      height: 36px;
      border-radius: 50%;
      border: 2px solid #fff;
      box-shadow: 0 2px 6px rgba(0, 0, 0, 0.3);
      background: #409eff;
    }

    .verified-badge {
      position: absolute;
      bottom: 0;
      right: 0;
      width: 16px;
      height: 16px;
      background: #67c23a;
      color: #fff;
      border-radius: 50%;
      font-size: 10px;
      display: flex;
      align-items: center;
      justify-content: center;
      border: 2px solid #fff;
    }
  }
}

:deep(.my-marker) {
  background: none !important;
  border: none !important;

  .my-marker-wrapper {
    width: 20px;
    height: 20px;
    position: relative;

    .my-marker-dot {
      width: 16px;
      height: 16px;
      background: #409eff;
      border-radius: 50%;
      border: 3px solid #fff;
      box-shadow: 0 0 0 4px rgba(64, 158, 255, 0.3);
    }
  }
}
</style>
