<template>
  <div class="design-page" style="height: 100%; display: flex; flex-direction: column">
    <!-- 进度条覆盖层 -->
    <div v-if="showProgress" class="progress-overlay">
      <div class="progress-container">
        <div class="progress-bar">
          <div class="progress-fill" :style="{ width: operationProgress + '%' }"></div>
        </div>
        <p class="progress-text">{{ currentOperation }}... {{ Math.round(operationProgress) }}%</p>
      </div>
    </div>

    <!-- 顶部工具栏：设计名称与保存 -->
    <header class="toolbar">
      <div style="display: flex; align-items: center; gap: 8px">
        <button
          @click="uiStore.toggleDrawer"
          aria-label="切换菜单"
          style="
            border: none;
            background: none;
            cursor: pointer;
            padding: 8px;
            display: flex;
            align-items: center;
            justify-content: center;
            border-radius: 50%;
            transition: background-color 0.2s;
          "
          class="toolbar-menu-btn"
        >
          <svg
            width="24"
            height="24"
            viewBox="0 0 24 24"
            fill="none"
            stroke="currentColor"
            stroke-width="2"
            stroke-linecap="round"
            stroke-linejoin="round"
          >
            <line x1="3" y1="12" x2="21" y2="12"></line>
            <line x1="3" y1="6" x2="21" y2="6"></line>
            <line x1="3" y1="18" x2="21" y2="18"></line>
          </svg>
        </button>
        <h2 class="page-title" style="font-size: 16px">{{ t('design.title') }}</h2>
        <span class="design-info" style="color: var(--text-secondary); font-size: 12px"
          >{{ t('design.objectCount') }}: {{ objectCount }}</span
        >
      </div>
      <div style="display: flex; align-items: center; gap: 8px">
        <!-- Salesperson Selector (Visible for customers with multiple salespersons) -->
        <select
          v-if="salespersons.length > 0"
          v-model="selectedSalespersonId"
          class="toolbar-select"
          style="
            padding: 4px;
            border-radius: 4px;
            border: 1px solid #ccc;
            font-size: 12px;
            margin-right: 4px;
            max-width: 120px;
          "
          @change="loadBranches"
        >
          <option value="" disabled>请选择销售顾问</option>
          <option v-for="sp in salespersons" :key="sp.id" :value="sp.id">
            {{ sp.account }}
          </option>
        </select>

        <select
          v-model="selectedBranchId"
          class="toolbar-select"
          style="
            padding: 4px;
            border-radius: 4px;
            border: 1px solid #ccc;
            font-size: 12px;
            margin-right: 8px;
          "
        >
          <option v-if="branches.length === 0" value="" disabled>{{ t('design.noBranch') }}</option>
          <option v-for="b in branches" :key="b.id" :value="b.id">{{ b.name }}</option>
        </select>
        <input
          class="toolbar-input"
          v-model="currentDesignName"
          :placeholder="t('design.designNamePlaceholder')"
        />
        <button class="toolbar-btn" @click="createNewDesign">{{ t('design.actions.new') }}</button>
        <button class="toolbar-btn" @click="openTemplateModal">模板库</button>
        <button v-if="isAdmin" class="toolbar-btn" @click="saveAsTemplate">存为模板</button>
        <button class="toolbar-btn primary" :disabled="isSaving" @click="saveDesign">
          {{ isSaving ? t('design.actions.saving') : t('design.actions.save') }}
        </button>
        <button class="toolbar-btn primary" @click="generateOrder">
          {{ t('design.actions.createOrder') }}
        </button>
        <button
          v-if="currentDesignId"
          class="toolbar-btn"
          :disabled="isSaving"
          @click="saveAsNewDesign"
        >
          {{ t('design.actions.saveAs') }}
        </button>
        <button class="toolbar-btn" @click="(showRecordPanel = true)">
          {{ t('design.actions.viewRecords') }}
        </button>
      </div>
    </header>

    <!-- 主要内容区域 -->
    <div class="design-workspace" :style="{ gridTemplateColumns: `${sidebarWidth}px 1fr 300px` }">
      <!-- 左侧素材库面板 -->
      <aside class="material-library" :class="{ 'mobile-hidden': mobileTab !== 'library' }">
        <div class="panel-header">
          <h3>{{ t('design.tabs.material') }}</h3>
          <button class="square-sync-btn" :disabled="syncLoading" @click="syncPatterns">
            {{ syncLoading ? t('design.material.syncing') : t('design.actions.update') }}
          </button>
        </div>
        <div class="panel-content">
          <!-- 素材分类标签 -->
          <div class="material-categories">
            <button
              v-for="category in materialCategories"
              :key="category.id"
              class="category-tab"
              :class="{ active: activeCategory === category.id }"
              @click="activeCategory = category.id"
            >
              {{ category.name }}
            </button>
          </div>

          <!-- 素材列表 -->
          <div class="material-list">
            <!-- 加载状态 -->
            <div v-if="isMaterialsLoading" class="material-loading">
              <div class="loading-spinner"></div>
              <p>{{ t('design.material.loading') }}</p>
            </div>

            <!-- Vase Control Panel -->
            <div v-if="activeCategory === 'vase'" class="vase-controls-panel">
              <div class="vase-toggle">
                <label>
                  <input
                    type="checkbox"
                    :checked="tombstoneStore.config.vaseLeftVisible !== false"
                    @change="
                      (e) => updateVaseVisibility('left', (e.target as HTMLInputElement).checked)
                    "
                  />
                  {{ t('design.material.leftVase') }}
                </label>
              </div>
              <div class="vase-toggle">
                <label>
                  <input
                    type="checkbox"
                    :checked="tombstoneStore.config.vaseRightVisible !== false"
                    @change="
                      (e) => updateVaseVisibility('right', (e.target as HTMLInputElement).checked)
                    "
                  />
                  {{ t('design.material.rightVase') }}
                </label>
              </div>
            </div>

            <!-- Persistent Tab Content (Lazy Loaded) -->
            <template v-for="cat in materialCategories" :key="cat.id">
              <div
                v-if="visitedCategories.has(cat.id)"
                v-show="activeCategory === cat.id"
                class="material-tab-content"
                style="height: 100%; display: flex; flex-direction: column"
              >
                <div
                  v-if="
                    categorizedLibraryItems[cat.id] && categorizedLibraryItems[cat.id].length > 0
                  "
                  class="material-grid"
                  style="margin-top: 12px"
                >
                  <div class="material-item" @click="triggerLocalAdd">
                    <div class="material-preview">
                      <svg width="32" height="32" viewBox="0 0 24 24" fill="currentColor">
                        <path d="M19,13H13V19H11V13H5V11H11V5H13V11H19V13Z" />
                      </svg>
                    </div>
                    <div class="material-info">
                      <span class="material-name">{{ t('design.actions.addLocal') }}</span>
                      <span class="material-type">{{ cat.name }}</span>
                    </div>
                  </div>
                  <div
                    v-for="tex in categorizedLibraryItems[cat.id]"
                    :key="tex.path"
                    class="material-item"
                    :draggable="true"
                    @dragstart="
                      (e) => {
                        const payload = JSON.stringify({
                          kind: 'library',
                          url: tex.url,
                          category: tex.category,
                          ext: tex.ext,
                          name: tex.name,
                        })
                        e.dataTransfer?.setData('text/plain', payload)
                        e.dataTransfer!.effectAllowed = 'copy'
                        e.dataTransfer!.dropEffect = 'copy'
                      }
                    "
                    @click="handleLibraryClick(tex)"
                  >
                    <div class="material-preview">
                      <img
                        v-if="tex.previewUrl"
                        :src="tex.previewUrl"
                        :alt="tex.name"
                        loading="lazy"
                      />
                      <img
                        v-else-if="previewCache.has(tex.path)"
                        :src="previewCache.get(tex.path)"
                        :alt="tex.name"
                        loading="lazy"
                      />
                      <div v-else-if="['glb', 'gltf'].includes(tex.ext)" class="preview-loading">
                        <div class="loading-spinner-small"></div>
                      </div>
                      <img v-else :src="tex.url" :alt="tex.name" loading="lazy" />
                    </div>
                    <div class="material-info">
                      <span class="material-name">{{ tex.name }}</span>
                      <span class="material-type">{{
                        tex.category === 'texture'
                          ? t('design.material.texture')
                          : t('design.material.model')
                      }}</span>
                      <!-- Debug Info -->
                      <div style="font-size: 8px; color: #aaa">
                        {{ tex.ext }} {{ tex.previewUrl ? '(Has Cover)' : '(No Cover)' }}
                      </div>
                    </div>
                    <div v-if="tex.source !== 'builtin'" class="material-actions">
                      <button class="action-btn" @click.stop="renameMaterial(tex)">
                        {{ t('design.actions.rename') }}
                      </button>
                      <button class="action-btn danger" @click.stop="deleteMaterial(tex)">
                        {{ t('design.actions.delete') }}
                      </button>
                    </div>
                  </div>
                </div>

                <div v-else class="material-empty">
                  <div class="empty-icon">
                    <svg width="48" height="48" viewBox="0 0 24 24" fill="currentColor">
                      <path
                        d="M12,2A10,10 0 0,0 2,12A10,10 0 0,0 12,22A10,10 0 0,0 22,12A10,10 0 0,0 12,2M12,4A8,8 0 0,1 20,12A8,8 0 0,1 12,20A8,8 0 0,1 4,12A8,8 0 0,1 12,4M7,10H17V12H7V10M7,14H17V16H7V14Z"
                      />
                    </svg>
                  </div>
                  <p>{{ t('design.material.empty') }}</p>
                  <div style="margin-top: 8px">
                    <button class="btn btn-secondary" @click="triggerLocalAdd">
                      {{ t('design.actions.addLocal') }}
                    </button>
                  </div>
                </div>
              </div>
            </template>

            <input
              ref="fileInput"
              type="file"
              style="display: none"
              :accept="fileAccept"
              @change="handleLocalFile"
            />
          </div>
        </div>
        <!-- Resize Handle -->
        <div class="resize-handle" @mousedown="startResize"></div>
      </aside>

      <!-- 中间3D画布区域 -->
      <main class="canvas-area" :class="{ 'mobile-hidden': mobileTab !== 'canvas' }">
        <!-- 3D画布容器 -->
        <div
          ref="canvasContainer"
          class="canvas-container"
          :class="{ 'drag-over': isDragOver }"
          @drop="handleDrop"
          @dragover.prevent="handleDragOver"
          @dragenter.prevent="handleDragEnter"
          @dragleave="handleDragLeave"
        >
          <button
            class="floating-clear"
            @click="clearCanvas"
            :disabled="isClearing || objectCount === 0"
          >
            {{ t('design.actions.clear') }}
          </button>

          <!-- View Controls removed as per request -->

          <TombstonePreview2D ref="preview2d" class="canvas-element" />

          <!-- 拖拽悬停状态 -->
          <div v-if="isDragOver" class="drag-overlay">
            <div class="drag-indicator">
              <svg width="48" height="48" viewBox="0 0 24 24" fill="currentColor">
                <path d="M19,13H13V19H11V13H5V11H11V5H13V11H19V13Z" />
              </svg>
              <p>{{ t('design.material.dropHint') }}</p>
            </div>
          </div>

          <!-- 加载状态 -->
          <div v-if="isLoading" class="canvas-loading">
            <div class="loading-spinner"></div>
            <p>{{ t('design.material.loadingScene') }}</p>
          </div>
        </div>
      </main>

      <!-- 右侧参数面板 -->
      <aside class="parameters-panel" :class="{ 'mobile-hidden': mobileTab !== 'properties' }">
        <DesignParametersPanel />
      </aside>

      <!-- 移动端底部切换 Tabs -->
      <div class="mobile-tabs">
        <button
          class="mobile-tab-btn"
          :class="{ active: mobileTab === 'library' }"
          @click.prevent="mobileTab = 'library'"
        >
          <svg
            width="24"
            height="24"
            viewBox="0 0 24 24"
            fill="none"
            stroke="currentColor"
            stroke-width="2"
          >
            <rect x="3" y="3" width="7" height="7"></rect>
            <rect x="14" y="3" width="7" height="7"></rect>
            <rect x="14" y="14" width="7" height="7"></rect>
            <rect x="3" y="14" width="7" height="7"></rect>
          </svg>
          <span>{{ t('design.tabs.material') }}</span>
        </button>
        <button
          class="mobile-tab-btn"
          :class="{ active: mobileTab === 'canvas' }"
          @click.prevent="mobileTab = 'canvas'"
        >
          <svg
            width="24"
            height="24"
            viewBox="0 0 24 24"
            fill="none"
            stroke="currentColor"
            stroke-width="2"
          >
            <path d="M12 19l7-7 3 3-7 7-3-3z"></path>
            <path d="M18 13l-1.5-7.5L2 2l3.5 14.5L13 18l5-5z"></path>
            <path d="M2 2l7.586 7.586"></path>
            <circle cx="11" cy="11" r="2"></circle>
          </svg>
          <span>{{ t('design.tabs.design') }}</span>
        </button>
        <button
          class="mobile-tab-btn"
          :class="{ active: mobileTab === 'properties' }"
          @click.prevent="mobileTab = 'properties'"
        >
          <svg
            width="24"
            height="24"
            viewBox="0 0 24 24"
            fill="none"
            stroke="currentColor"
            stroke-width="2"
          >
            <circle cx="12" cy="12" r="3"></circle>
            <path
              d="M19.4 15a1.65 1.65 0 0 0 .33 1.82l.06.06a2 2 0 0 1 0 2.83 2 2 0 0 1-2.83 0l-.06-.06a1.65 1.65 0 0 0-1.82-.33 1.65 1.65 0 0 0-1 1.51V21a2 2 0 0 1-2 2 2 2 0 0 1-2-2v-.09A1.65 1.65 0 0 0 9 19.4a1.65 1.65 0 0 0-1.82.33l-.06.06a2 2 0 0 1-2.83 0 2 2 0 0 1 0-2.83l.06-.06a1.65 1.65 0 0 0 .33-1.82 1.65 1.65 0 0 0-1.51-1H3a2 2 0 0 1-2-2 2 2 0 0 1 2-2h.09A1.65 1.65 0 0 0 4.6 9a1.65 1.65 0 0 0-.33-1.82l-.06-.06a2 2 0 0 1 0-2.83 2 2 0 0 1 2.83 0l.06.06a1.65 1.65 0 0 0 1.82.33H9a1.65 1.65 0 0 0 1-1.51V3a2 2 0 0 1 2-2 2 2 0 0 1 2 2v.09a1.65 1.65 0 0 0 1 1.51 1.65 1.65 0 0 0 1.82-.33l.06-.06a2 2 0 0 1 2.83 0 2 2 0 0 1 0 2.83l-.06.06a1.65 1.65 0 0 0-.33 1.82V9a1.65 1.65 0 0 0 1.51 1H21a2 2 0 0 1 2 2 2 2 0 0 1-2 2h-.09a1.65 1.65 0 0 0-1.51 1z"
            ></path>
          </svg>
          <span>{{ t('design.tabs.property') }}</span>
        </button>
      </div>

      <!-- AI Assistant Panel -->
      <div ref="aiContainer" class="ai-assistant-container" :style="aiContainerStyle">
        <div v-if="showAIChat" class="ai-chat-panel" :style="aiPanelPosition">
          <div class="ai-chat-header" @mousedown="startDrag" style="cursor: grab">
            <h3>{{ t('design.ai.title') }}</h3>
            <div
              class="header-controls"
              style="display: flex; gap: 8px; margin-left: auto; margin-right: 8px"
            >
              <button
                class="icon-btn"
                :class="{ active: isHandsFreeMode }"
                @click="toggleHandsFree"
                :title="
                  isHandsFreeMode
                    ? t('design.ai.handsFreeMode.on')
                    : t('design.ai.handsFreeMode.off')
                "
              >
                {{ isHandsFreeMode ? '♾️' : '💬' }}
              </button>
              <button
                class="icon-btn"
                :class="{ active: enableTTS }"
                @click="enableTTS = !enableTTS"
                :title="enableTTS ? t('design.ai.tts.off') : t('design.ai.tts.on')"
              >
                {{ enableTTS ? '🔊' : '🔇' }}
              </button>
              <button
                v-if="isSpeaking"
                class="icon-btn danger"
                @click="stopSpeaking"
                :title="t('design.ai.stopSpeaking')"
              >
                ⏹
              </button>
            </div>
            <button class="close-btn" @click="showAIChat = false">×</button>
          </div>
          <div class="ai-chat-history">
            <div v-for="(msg, idx) in aiHistory" :key="idx" :class="['chat-message', msg.role]">
              <div class="message-content">{{ msg.content }}</div>
            </div>
            <div v-if="isAILoading" class="chat-message ai loading">
              <div class="typing-indicator"><span></span><span></span><span></span></div>
            </div>
          </div>
          <div class="ai-chat-input">
            <button
              class="mic-btn"
              :class="{ listening: isListening, 'hands-free': isHandsFreeMode }"
              @click="toggleVoiceInput"
              @contextmenu.prevent="toggleHandsFree"
              :title="
                isHandsFreeMode
                  ? t('design.ai.handsFreeMode.tooltipOn')
                  : t('design.ai.handsFreeMode.tooltipOff')
              "
            >
              {{ isListening ? '🔴' : isHandsFreeMode ? '♾️' : '🎤' }}
            </button>
            <input
              v-model="aiInput"
              @keyup.enter="handleAISend"
              :placeholder="isListening ? t('design.ai.listening') : t('design.ai.placeholder')"
              :disabled="isAILoading"
            />
            <button @click="handleAISend" :disabled="!aiInput || isAILoading">
              {{ t('design.ai.send') }}
            </button>
          </div>
        </div>
        <button
          class="ai-float-btn"
          @click="toggleAIChat"
          @mousedown="startDrag"
          :title="t('design.ai.floatTitle')"
          style="cursor: grab"
        >
          <svg
            width="24"
            height="24"
            viewBox="0 0 24 24"
            fill="none"
            stroke="currentColor"
            stroke-width="2"
          >
            <path
              d="M21 11.5a8.38 8.38 0 0 1-.9 3.8 8.5 8.5 0 0 1-7.6 4.7 8.38 8.38 0 0 1-3.8-.9L3 21l1.9-5.7a8.38 8.38 0 0 1-.9-3.8 8.5 8.5 0 0 1 4.7-7.6 8.38 8.38 0 0 1 3.8-.9h.5a8.48 8.48 0 0 1 8 8v.5z"
            ></path>
          </svg>
        </button>
      </div>

      <!-- 设计记录面板 -->
      <div v-if="showRecordPanel" class="record-overlay" @click.self="showRecordPanel = false">
        <div class="record-panel">
          <div class="record-header">
            <h3>{{ t('design.records.title') }}</h3>
            <button class="stats-close" @click="showRecordPanel = false">×</button>
          </div>
          <div class="record-list">
            <div style="display: flex; align-items: center; gap: 8px; margin-bottom: 12px">
              <input
                class="form-control"
                v-model="recordKeyword"
                :placeholder="t('design.records.searchPlaceholder')"
                style="max-width: 240px"
              />
              <span style="color: var(--text-secondary)">{{
                t('design.records.total', { count: recordTotal })
              }}</span>
            </div>

            <div v-if="recordsLoading" class="material-empty" style="padding: 16px">
              <p>{{ t('design.records.loading') }}</p>
            </div>

            <div v-else-if="filteredUserDesigns.length > 0" class="material-grid">
              <div v-for="rec in filteredUserDesigns" :key="rec.id" class="material-item">
                <div class="material-preview">
                  <img
                    v-if="rec.thumbnail"
                    :src="rec.thumbnail"
                    :alt="rec.name"
                    loading="lazy"
                    width="160"
                    height="100"
                    style="object-fit: cover"
                  />
                  <div v-else class="material-placeholder">{{ (rec.name || '?').charAt(0) }}</div>
                </div>
                <div class="material-info">
                  <span class="material-name">{{ rec.name }}</span>
                  <span class="material-type">{{
                    (rec.updateTime || rec.createTime || '').slice(0, 19).replace('T', ' ')
                  }}</span>
                </div>
                <div style="display: flex; gap: 8px; margin-top: 8px">
                  <button class="btn btn-secondary" @click="openDesign(rec.id)">
                    {{ t('design.records.open') }}
                  </button>
                  <button class="btn btn-secondary danger" @click="removeDesignRecord(rec.id)">
                    {{ t('design.records.delete') }}
                  </button>
                </div>
              </div>
            </div>

            <div v-else class="material-empty" style="padding: 16px">
              <p>{{ t('design.records.empty') }}</p>
              <div v-if="designRecords.length > 0" class="material-grid">
                <div v-for="rec in designRecords" :key="rec.id" class="material-item">
                  <div class="material-preview">
                    <img
                      v-if="rec.thumbnail"
                      :src="rec.thumbnail"
                      :alt="rec.name"
                      loading="lazy"
                      width="160"
                      height="100"
                      style="object-fit: cover"
                    />
                    <div v-else class="material-placeholder">{{ rec.name.charAt(0) }}</div>
                  </div>
                  <div class="material-info">
                    <span class="material-name">{{ rec.name }}</span>
                    <span class="material-type">{{
                      (rec.updateTime || rec.createTime || '').slice(0, 19).replace('T', ' ')
                    }}</span>
                  </div>
                  <div style="display: flex; gap: 8px; margin-top: 8px">
                    <button class="btn btn-secondary" @click="openDesign(rec.id)">打开</button>
                    <button class="btn btn-secondary danger" @click="removeDesignRecord(rec.id)">
                      删除
                    </button>
                  </div>
                </div>
              </div>
              <p v-else>暂无记录，先保存一个设计吧</p>
            </div>
          </div>
          <div
            style="
              display: flex;
              justify-content: space-between;
              align-items: center;
              padding: 8px 16px;
            "
          >
            <div style="display: flex; gap: 8px; align-items: center">
              <button
                class="btn btn-secondary"
                :disabled="recordPage <= 1"
                @click="(recordPage = recordPage - 1)"
              >
                {{ t('design.records.prevPage') }}
              </button>
              <button
                class="btn btn-secondary"
                :disabled="recordPage * recordSize >= recordTotal"
                @click="(recordPage = recordPage + 1)"
              >
                {{ t('design.records.nextPage') }}
              </button>
              <span style="color: var(--text-secondary)">{{
                t('design.records.page', { page: recordPage })
              }}</span>
            </div>
          </div>
          <div class="record-footer">
            <button class="btn btn-secondary" @click="showRecordPanel = false">
              {{ t('design.records.close') }}
            </button>
          </div>
        </div>
      </div>

      <!-- Template Panel -->
      <div v-if="showTemplatePanel" class="record-overlay" @click.self="showTemplatePanel = false">
        <div class="record-panel">
          <div class="record-header">
            <h3>设计模板库</h3>
            <button class="stats-close" @click="showTemplatePanel = false">×</button>
          </div>
          <div class="record-list">
            <div v-if="templatesLoading" class="material-empty" style="padding: 16px">
              <p>{{ t('design.records.loading') }}</p>
            </div>

            <div v-else-if="templates.length > 0" class="material-grid">
              <div v-for="tmpl in templates" :key="tmpl.id" class="material-item">
                <div class="material-preview">
                  <img
                    v-if="tmpl.thumbnail"
                    :src="tmpl.thumbnail"
                    :alt="tmpl.name"
                    loading="lazy"
                    width="160"
                    height="100"
                    style="object-fit: cover"
                  />
                  <div v-else class="material-placeholder">{{ tmpl.name.charAt(0) }}</div>
                </div>
                <div class="material-info">
                  <span class="material-name">{{ tmpl.name }}</span>
                  <span class="material-type">{{
                    (tmpl.updateTime || tmpl.createTime || '').slice(0, 19).replace('T', ' ')
                  }}</span>
                </div>
                <div style="display: flex; gap: 8px; margin-top: 8px">
                  <button class="btn btn-primary" @click="loadTemplate(tmpl.id)">使用此模板</button>
                </div>
              </div>
            </div>

            <div v-else class="material-empty" style="padding: 16px">
              <p>暂无模板</p>
            </div>
          </div>
          <div class="record-footer">
            <button class="btn btn-secondary" @click="showTemplatePanel = false">
              {{ t('design.records.close') }}
            </button>
          </div>
        </div>
      </div>
    </div>

    <!-- Design Assistant Chat -->
    <DesignAssistantChat />
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed, onMounted, onUnmounted, watch, nextTick } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useI18n } from 'vue-i18n'
import { toast } from 'vue3-toastify'

import DesignAssistantChat from '@/components/DesignAssistantChat.vue'
import { HistoryManager } from '@/utils/history-manager'
import { UserRole } from '@/types/role'
import {
  saveDesign as saveDesignAPI,
  updateDesign,
  deleteDesign,
  listDesigns,
  getDesignById,
  type SaveDesignDTO,
  type DesignEntity,
} from '@/api/design'
import {
  uploadPattern,
  getPatterns,
  getPatternById,
  downloadPattern,
  updatePattern,
  deletePattern,
  type PatternVO,
} from '@/api/pattern'
import {
  getBranchListApi,
  getBranchByIdApi,
  getBranchesBySalespersonApi,
  type Branch,
} from '@/api/branch'
import { getBranchPatternsApi, assignPatternBranchApi } from '@/api/pattern-branch'
import { getUserBranchRolesApi, getMySalesAdvisorsApi } from '@/api/user-branch'
import TombstonePreview2D from '@/components/TombstonePreview2D.vue'
import DesignParametersPanel from '@/components/DesignParametersPanel.vue'
import { useAuthStore } from '@/stores/auth'
import { useTombstoneStore } from '@/stores/tombstone'
import { useUIStore } from '@/stores/ui'
import { ModelPreviewGenerator } from '@/utils/model-preview'

import { sendChat } from '@/api/mcp'
import { aiExecutor, type AIResponse } from '@/utils/ai-executor'
import { useSpeech } from '@/composables/useSpeech'
import { materialAssets } from '@/utils/material-assets'

const { t } = useI18n()
const uiStore = useUIStore()

// 接口定义
interface Material {
  id: string
  name: string
  type: string
  category: string
  preview?: string
  model?: string
  defaultColor?: string
}

// 响应式状态
const preview2d = ref()
const canvasContainer = ref<HTMLElement>()
const canvasElement = ref<HTMLCanvasElement>()
const isLoading = ref(false)
const isSaving = ref(false)
const activeCategory = ref('base') // Default to base
const currentView = ref<'front' | 'left' | 'right' | 'top'>('front')
// 记录已访问过的分类，用于懒加载和保持 DOM
const visitedCategories = ref(new Set<string>(['base']))

watch(activeCategory, (val) => {
  visitedCategories.value.add(val)
})

const router = useRouter()
const route = useRoute()
const isMaterialsLoading = ref(false)
const isDragOver = ref(false)
const mobileTab = ref('canvas') // 控制移动端底部 Tab 切换

const showSalespersonModal = ref(false)
const salespersons = ref<any[]>([])
const selectedSalespersonId = ref<string>('')

const showTemplatePanel = ref(false)
const templates = ref<DesignEntity[]>([])
const templatesLoading = ref(false)

const isAdmin = computed(() => {
  return (
    authStore.user?.role === UserRole.ADMIN ||
    authStore.user?.role === UserRole.SUPERADMIN ||
    authStore.user?.role === UserRole.BRANCH_ADMIN
  )
})

// Sidebar Resizing
const sidebarWidth = ref(360)
const isResizing = ref(false)

const startResize = () => {
  isResizing.value = true
  document.addEventListener('mousemove', onResize)
  document.addEventListener('mouseup', stopResize)
  document.body.style.cursor = 'col-resize'
  // Prevent text selection during resize
  document.body.style.userSelect = 'none'
}

const onResize = (e: MouseEvent) => {
  if (isResizing.value) {
    // Limit width between 240px and 600px
    const newWidth = Math.max(240, Math.min(600, e.clientX))
    sidebarWidth.value = newWidth
  }
}

const stopResize = () => {
  isResizing.value = false
  document.removeEventListener('mousemove', onResize)
  document.removeEventListener('mouseup', stopResize)
  document.body.style.cursor = ''
  document.body.style.userSelect = ''
}

// Branch & Pattern Filtering State
const branches = ref<Branch[]>([])
const selectedBranchId = ref<string>('')
const allowedPatternIds = ref<Set<string>>(new Set())
const allDbPatterns = ref<PatternVO[]>([])
const dbPatternMap = computed(() => {
  const map = new Map<string, string>() // URL -> ID
  allDbPatterns.value.forEach((p) => {
    if (p.imageUrl) map.set(p.imageUrl, p.id)
  })
  return map
})

// Fetch Data
const checkSalesperson = async () => {
  if (authStore.isCustomer) {
    try {
      const sales = await getMySalesAdvisorsApi()
      salespersons.value = sales
      if (sales.length >= 1) {
        // Default to the first one, but don't show modal anymore
        selectedSalespersonId.value = sales[0].id
      }
    } catch (e) {
      console.error('Failed to load salespersons', e)
    }
  }
}

const loadBranches = async () => {
  // If customer has selected a salesperson, load only that salesperson's branches
  if (authStore.isCustomer && selectedSalespersonId.value) {
    try {
      const spBranches = await getBranchesBySalespersonApi(selectedSalespersonId.value)
      branches.value = spBranches
      if (spBranches.length > 0) {
        selectedBranchId.value = spBranches[0].id
      } else {
        selectedBranchId.value = ''
      }
    } catch (e) {
      console.error('Failed to load salesperson branches', e)
      branches.value = []
    }
    return
  }

  let allBranches: Branch[] = []
  try {
    allBranches = await getBranchListApi()
  } catch (e) {
    console.warn('Failed to load all branches, trying fallback...', e)
  }

  try {
    if (authStore.user?.userId) {
      if (authStore.isSuperAdmin) {
        branches.value = allBranches
      } else {
        const userRoles = await getUserBranchRolesApi(authStore.user.userId)
        // Ensure IDs are strings for comparison
        const boundBranchIds = new Set(userRoles.map((r) => String(r.branchId)))
        let availableBranches = allBranches.filter((b) => boundBranchIds.has(String(b.id)))

        // Fallback: If listAllBranches failed or returned nothing (e.g. permission issue), fetch them individually
        if (availableBranches.length === 0 && boundBranchIds.size > 0) {
          try {
            const promises = Array.from(boundBranchIds).map((bid) =>
              getBranchByIdApi(bid).catch(() => null),
            )
            const results = await Promise.all(promises)
            availableBranches = results.filter((b): b is Branch => !!b)
          } catch (err) {
            console.error('Failed to fetch individual branches', err)
          }
        }

        branches.value = availableBranches
      }

      // Default select first branch
      if (branches.value.length > 0) {
        selectedBranchId.value = branches.value[0].id
      }
    } else {
      branches.value = []
    }
  } catch (e) {
    console.error('Failed to load branches', e)
  }
}

// Template Functions
const fetchTemplates = async () => {
  templatesLoading.value = true
  try {
    const list = await listDesigns(undefined, true)
    // 尝试从 config 中解析 thumbnail
    templates.value = list.map((item) => {
      if (!item.thumbnail && item.config) {
        try {
          const cfg = JSON.parse(item.config)
          if (cfg.thumbnail) {
            return { ...item, thumbnail: cfg.thumbnail }
          }
        } catch (e) {
          // ignore parse error
        }
      }
      return item
    })
  } catch (e) {
    console.error(e)
    toast.error('加载模板失败')
  } finally {
    templatesLoading.value = false
  }
}

const openTemplateModal = () => {
  showTemplatePanel.value = true
  fetchTemplates()
}

const saveAsTemplate = async () => {
  if (!currentDesignName.value || currentDesignName.value === '未命名设计') {
    toast.warning('请输入设计名称')
    return
  }
  const confirmed = confirm(`确定要将当前设计 "${currentDesignName.value}" 保存为模板吗？`)
  if (!confirmed) return

  isSaving.value = true
  try {
    // Generate thumbnail
    let thumbnail = ''
    try {
      thumbnail = preview2d.value?.getDataURL('image/jpeg', 0.6) || ''
    } catch (e) {
      console.warn('Failed to capture thumbnail', e)
    }

    // 更新 store 中的 name，保持一致
    tombstoneStore.config.name = currentDesignName.value

    const designData: SaveDesignDTO = {
      name: currentDesignName.value,
      creatorId: authStore.user?.userId || '0',
      status: 'published',
      config: JSON.stringify({
        ...tombstoneStore.config,
        thumbnail,
      }),
      isTemplate: true,
    }

    await saveDesignAPI(designData)
    toast.success('模板保存成功')
  } catch (e: any) {
    console.error(e)
    toast.error(e.message || '保存失败')
  } finally {
    isSaving.value = false
  }
}

const loadTemplate = async (id: string) => {
  isLoading.value = true
  try {
    const design = await getDesignById(id)
    if (design.config) {
      const cfg = JSON.parse(design.config)

      // Update store
      tombstoneStore.update(cfg)

      // Force preview regeneration if needed (optional)
      // await restoreGeneratedImages(tombstoneStore.config)

      toast.success('模板加载成功')
    }
    showTemplatePanel.value = false
  } catch (e) {
    console.error(e)
    toast.error('加载模板失败')
  } finally {
    isLoading.value = false
  }
}

const CACHE_PATTERNS_KEY = 'stone_design_patterns_cache'

const loadDbPatterns = async () => {
  // 1. Load from cache for instant display
  const cached = localStorage.getItem(CACHE_PATTERNS_KEY)
  if (cached) {
    try {
      const parsed = JSON.parse(cached)
      if (Array.isArray(parsed) && parsed.length > 0) {
        allDbPatterns.value = parsed
        // Update UI with cached data immediately
        await syncPatterns(true, parsed)
      }
    } catch (e) {
      console.warn('Failed to parse cached patterns', e)
    }
  }

  // 2. Fetch fresh data (background)
  syncPatterns(true).catch((e) => {
    console.error('Failed to load fresh patterns', e)
  })
}

// Watch Branch Selection
watch(selectedBranchId, async (newId) => {
  if (!newId) {
    allowedPatternIds.value.clear()
    return
  }
  try {
    const pbs = await getBranchPatternsApi(newId)
    allowedPatternIds.value = new Set(pbs.map((pb) => pb.patternId))
    // Ensure we have the latest DB patterns to map builtin items
    if (allDbPatterns.value.length === 0) {
      await loadDbPatterns()
    }

    // Fallback: If we still have missing patterns (e.g. user can't list all), fetch them individually
    const missingIds = Array.from(allowedPatternIds.value).filter(
      (id) => !allDbPatterns.value.some((p) => String(p.id) === String(id)),
    )
    if (missingIds.length > 0) {
      try {
        const promises = missingIds.map((id) => getPatternById(id).catch(() => null))
        const results = await Promise.all(promises)
        const validResults = results.filter((p): p is PatternVO => !!p)
        allDbPatterns.value.push(...validResults)
      } catch (e) {
        console.error('Failed to fetch individual patterns', e)
      }
    }
  } catch (e) {
    console.error('Failed to load branch patterns', e)
    toast.error(t('design.messages.loadBranchPatternsFailed'))
  }
})

// AI Assistant State
const showAIChat = ref(false)
const aiInput = ref('')
const isAILoading = ref(false)
const aiHistory = ref<{ role: 'user' | 'ai'; content: string }[]>([
  { role: 'ai', content: t('design.ai.welcome') },
])

// AI Assistant Dragging Logic
const aiContainer = ref<HTMLElement>()
const aiPosition = ref<{ left?: string; top?: string; right?: string; bottom?: string }>({
  right: '24px',
  bottom: '24px',
})
const isDraggingAI = ref(false)
const dragStartPos = { x: 0, y: 0 }
let dragStartOffset = { x: 0, y: 0 }

const aiContainerStyle = computed(() => {
  return {
    left: aiPosition.value.left,
    top: aiPosition.value.top,
    right: aiPosition.value.right,
    bottom: aiPosition.value.bottom,
    position: 'fixed' as const, // Use fixed positioning for dragging
  }
})

const aiPanelPosition = computed(() => {
  const style: any = { right: '0' }
  const topStr = aiPosition.value.top

  // Determine if we should show panel above or below the button
  // Default (no top set) is bottom-right corner -> show above
  let showAbove = true

  if (topStr && topStr !== 'auto') {
    const top = parseInt(topStr)
    // If button is in top half of screen, show panel below it
    if (top < window.innerHeight / 2) {
      showAbove = false
    }
  }

  if (showAbove) {
    style.bottom = '60px'
    style.top = 'auto'
  } else {
    style.top = '60px'
    style.bottom = 'auto'
  }

  return style
})

const startDrag = (e: MouseEvent) => {
  // Only left click
  if (e.button !== 0) return

  // If target is button/input inside header, don't drag
  const target = e.target as HTMLElement
  // Exception: The main float button itself should be draggable
  const isFloatBtn = target.closest('.ai-float-btn')

  if (
    !isFloatBtn &&
    (target.tagName === 'BUTTON' || target.tagName === 'INPUT' || target.closest('button'))
  ) {
    return
  }

  e.preventDefault() // Prevent text selection

  const el = aiContainer.value
  if (!el) return

  const rect = el.getBoundingClientRect()
  dragStartOffset = {
    x: e.clientX - rect.left,
    y: e.clientY - rect.top,
  }

  // Switch to fixed positioning if not already
  // Calculate current fixed position based on rect
  aiPosition.value = {
    left: `${rect.left}px`,
    top: `${rect.top}px`,
    right: 'auto',
    bottom: 'auto',
  }

  isDraggingAI.value = false // Will set to true on first move
  window.addEventListener('mousemove', onDrag)
  window.addEventListener('mouseup', stopDrag)
}

const onDrag = (e: MouseEvent) => {
  isDraggingAI.value = true
  const x = e.clientX - dragStartOffset.x
  const y = e.clientY - dragStartOffset.y

  // Boundary checks (keep within window)
  const maxX = window.innerWidth - (aiContainer.value?.offsetWidth || 0)
  const maxY = window.innerHeight - (aiContainer.value?.offsetHeight || 0)

  const clampedX = Math.max(0, Math.min(x, maxX))
  const clampedY = Math.max(0, Math.min(y, maxY))

  aiPosition.value = {
    left: `${clampedX}px`,
    top: `${clampedY}px`,
    right: 'auto',
    bottom: 'auto',
  }
}

const stopDrag = () => {
  window.removeEventListener('mousemove', onDrag)
  window.removeEventListener('mouseup', stopDrag)
  // Defer resetting isDraggingAI to allow click handler to check it
  setTimeout(() => {
    isDraggingAI.value = false
  }, 0)
}

const toggleAIChat = () => {
  if (!isDraggingAI.value) {
    showAIChat.value = !showAIChat.value
  }
}

// Speech Integration
const {
  isListening,
  isSpeaking,
  transcript,
  interimTranscript,
  startListening,
  stopListening,
  speak,
  stopSpeaking,
} = useSpeech()
const enableTTS = ref(true) // Toggle for Text-to-Speech
const isHandsFreeMode = ref(false) // Toggle for Hands-free continuous mode

// Auto-fill input and handle continuous mode
watch(transcript, (newVal) => {
  if (newVal) {
    aiInput.value = newVal

    // Auto send in Hands-free mode
    if (isHandsFreeMode.value) {
      handleAISend()
    }
  }
})

// Show interim results
watch(interimTranscript, (newVal) => {
  if (newVal && isListening.value) {
    // Show partial result as placeholder or value
    aiInput.value = newVal
  }
})

// Continuous Conversation Loop
watch(isSpeaking, (speaking) => {
  // If TTS finished and we are in hands-free mode, start listening again
  if (!speaking && isHandsFreeMode.value && !isAILoading.value) {
    console.log('[Auto-Wakeup] TTS finished, restarting listener...')
    // Add a small delay to avoid picking up system sound echoes
    setTimeout(() => {
      if (!isListening.value) {
        startListening()
      }
    }, 800)
  }
})

const toggleVoiceInput = () => {
  if (isListening.value) {
    stopListening()
  } else {
    startListening()
  }
}

const toggleHandsFree = () => {
  isHandsFreeMode.value = !isHandsFreeMode.value
  if (isHandsFreeMode.value) {
    if (!isListening.value && !isSpeaking.value && !isAILoading.value) {
      startListening()
    }
    toast.info(t('design.messages.handsFreeOn'))
  } else {
    // If we were just listening waiting for command, stop it
    if (isListening.value && !aiInput.value) {
      stopListening()
    }
    stopSpeaking()
    toast.info(t('design.messages.handsFreeOff'))
  }
}

const handleAISend = async () => {
  const content = aiInput.value.trim()
  if (!content) return

  // Stop listening if sending
  if (isListening.value) stopListening()

  // Add user message
  aiHistory.value.push({ role: 'user', content })
  aiInput.value = ''
  isAILoading.value = true

  // Scroll to bottom
  nextTick(() => {
    const container = document.querySelector('.ai-chat-history')
    if (container) container.scrollTop = container.scrollHeight
  })

  try {
    // Try local English command first
    let response = aiExecutor.matchLocalCommand(content)

    if (!response) {
      // Call Backend MCP Chat API
      response = await sendChat(
        content,
        currentDesignId.value ? Number(currentDesignId.value) : undefined,
      )
    }

    // Execute the instruction returned by backend
    if (response) {
      const resultMsg = await aiExecutor.executeResponse(response)
      const reply = resultMsg || t('design.messages.executeSuccess')
      aiHistory.value.push({ role: 'ai', content: reply })

      // Speak the response
      if (enableTTS.value) {
        speak(reply)
      } else {
        // If TTS is disabled, we need to manually trigger the loop if in hands-free
        if (isHandsFreeMode.value) {
          console.log('[Auto-Wakeup] TTS disabled, restarting listener manually...')
          setTimeout(() => {
            if (!isListening.value) startListening()
          }, 800)
        }
      }
    } else {
      // No response but successful call?
      if (isHandsFreeMode.value && !enableTTS.value) {
        setTimeout(() => {
          if (!isListening.value) startListening()
        }, 800)
      }
    }
  } catch (e: any) {
    console.error('AI execution failed', e)
    const readableMessage =
      e?.message ||
      (typeof e === 'string'
        ? e
        : (() => {
            try {
              return JSON.stringify(e)
            } catch {
              return '未知错误'
            }
          })())
    const errorMsg = t('design.messages.executeError', { message: readableMessage })
    aiHistory.value.push({ role: 'ai', content: errorMsg })
    if (enableTTS.value) {
      speak(errorMsg)
    } else if (isHandsFreeMode.value) {
      setTimeout(() => {
        if (!isListening.value) startListening()
      }, 800)
    }
  } finally {
    isAILoading.value = false
    nextTick(() => {
      const container = document.querySelector('.ai-chat-history')
      if (container) container.scrollTop = container.scrollHeight
    })
  }
}

// History Manager
let modelPreviewGen: ModelPreviewGenerator | null = null
const historyManager = new HistoryManager()

// 素材数据
const materialCategories = computed(() => [
  { id: 'base', name: t('design.categories.base') },
  { id: 'tablet', name: t('design.categories.tablet') },
  { id: 'vase', name: t('design.categories.vase') },
  { id: 'ceramic', name: t('design.categories.ceramic') },
  { id: 'texture', name: t('design.categories.texture') },
  { id: 'art', name: t('design.categories.art') },
])

const materials = ref<Material[]>([])
const textureModules = materialAssets

type LibraryItem = {
  path: string
  url: string
  category: string
  name: string
  ext: string
  id?: string
  source: 'builtin' | 'user' | 'remote'
  previewUrl?: string
}

const rawBuiltinItems = computed<LibraryItem[]>(() => {
  return Object.entries(textureModules).map(([path, url]) => {
    const parts = path.split('/')
    // 路径形如 /design_material_library/<category>/<...>
    let category = (parts[2] || 'texture').toLowerCase()
    if (category === 'material_texture_map') category = 'texture'
    if (category === 'art') category = 'art'
    const name = parts[parts.length - 1]
    let ext = name.split('.').pop()?.toLowerCase() || ''
    // Ensure ext is correct for known types
    if (name.toLowerCase().endsWith('.glb')) ext = 'glb'
    else if (name.toLowerCase().endsWith('.gltf')) ext = 'gltf'
    else if (name.toLowerCase().endsWith('.png')) ext = 'png'
    else if (name.toLowerCase().endsWith('.jpg') || name.toLowerCase().endsWith('.jpeg'))
      ext = 'jpg'

    return { path, url, category, name, ext, source: 'builtin' as const }
  })
})

const allLibraryItems = computed(() => {
  const rawItems = [...rawBuiltinItems.value, ...userLibraryItems.value]

  // Group by category to find matching images for GLB files
  const itemsByCategory: Record<string, typeof rawItems> = {}
  rawItems.forEach((item) => {
    if (!itemsByCategory[item.category]) itemsByCategory[item.category] = []
    itemsByCategory[item.category].push(item)
  })

  // Post-process: attach preview images to GLB items
  // First pass: collect all preview images
  const previewImages = new Set<string>()

  // Second pass: attach previews and identify which images are used as previews
  const processedItems = rawItems.map((item) => {
    if (['glb', 'gltf'].includes(item.ext)) {
      // Allow matching across ALL categories, not just the same category
      // This solves the issue where users upload the cover as 'picture' but the model as 'vase'
      const candidates = rawItems
      // Robust extension removal
      const lastDotIndex = item.name.lastIndexOf('.')
      const baseName = (
        lastDotIndex > 0 ? item.name.substring(0, lastDotIndex) : item.name
      ).toLowerCase()
      // Normalize: remove _ - . and space for looser matching
      const normalizedBaseName = baseName.replace(/[ _.-]/g, '')

      // DEBUG: Log matching process for specific items
      if (item.name.toLowerCase().includes('flat') || item.name.toLowerCase().includes('vase')) {
        console.log(`[Material Matching] Checking GLB: ${item.name} (Cat: ${item.category})`, {
          baseName,
          normalizedBaseName,
          candidatesCount: candidates.length,
          candidateDetails: candidates.map((c) => `${c.name} [${c.ext}]`),
          selfPath: item.path,
        })
      }

      // Find all potential matches
      const matches = candidates.filter((c) => {
        if (!['png', 'jpg', 'jpeg', 'webp'].includes(c.ext)) return false
        if (c.path === item.path) return false // Don't match self

        const cLastDotIndex = c.name.lastIndexOf('.')
        const cBaseName = (
          cLastDotIndex > 0 ? c.name.substring(0, cLastDotIndex) : c.name
        ).toLowerCase()
        const normalizedCBaseName = cBaseName.replace(/[ _.-]/g, '')

        // Match if one contains the other (normalized)
        // OR if the raw base names contain each other (for cases like "flat_top" in "Flat_Top_Standard")
        // Also check if the image name starts with the model name (common pattern)
        // Or if the model name starts with the image name
        const match =
          baseName.startsWith(cBaseName) ||
          cBaseName.startsWith(baseName) ||
          normalizedBaseName.includes(normalizedCBaseName) ||
          normalizedCBaseName.includes(normalizedBaseName) ||
          baseName.includes(cBaseName) ||
          cBaseName.includes(baseName) ||
          normalizedCBaseName.startsWith(normalizedBaseName) ||
          normalizedBaseName.startsWith(normalizedCBaseName)

        if (item.name.toLowerCase().includes('flat') && c.name.toLowerCase().includes('flat')) {
          console.log(`  - Comparing with ${c.name}:`, { cBaseName, normalizedCBaseName, match })
        }
        return match
      })

      if (matches.length > 0) {
        // Prioritize same source (User GLB prefers User PNG, Builtin GLB prefers Builtin PNG)
        matches.sort((a, b) => {
          const aSame = a.source === item.source ? 1 : 0
          const bSame = b.source === item.source ? 1 : 0
          return bSame - aSame
        })

        const previewImg = matches[0]
        previewImages.add(previewImg.path)
        return { ...item, previewUrl: previewImg.url }
      }
    }
    return item
  })

  // Third pass: filter out items that are used as previews
  const finalItems = processedItems.filter((item) => !previewImages.has(item.path))

  console.log('[Material Library] Processed items:', {
    total: rawItems.length,
    processed: processedItems.length,
    final: finalItems.length,
    previewImagesSize: previewImages.size,
  })
  return finalItems
})

const baseModelUrl = computed(() => {
  const baseItem = rawBuiltinItems.value.find((i) => i.category === 'base' && i.ext === 'glb')
  return baseItem ? baseItem.url : undefined
})

const userLibraryItems = ref<LibraryItem[]>([])

// 优化：按分类缓存所有素材，避免切换时重新计算
const categorizedLibraryItems = computed(() => {
  const result: Record<string, LibraryItem[]> = {}

  // 使用经过配对处理的所有项目
  const allItems = allLibraryItems.value

  materialCategories.value.forEach((cat) => {
    let items = allItems.filter((i) => i.category === cat.id)

    if (selectedBranchId.value) {
      items = items.filter((item) => {
        // Allow local uploads (no ID yet)
        if (item.source === 'user') return true

        if (item.id) {
          return allowedPatternIds.value.has(String(item.id))
        }
        const dbId = dbPatternMap.value.get(item.url) || dbPatternMap.value.get(item.path)
        if (dbId) {
          return allowedPatternIds.value.has(String(dbId))
        }
        return false
      })
    } else {
      // If no branch selected, no materials available
      items = []
    }
    result[cat.id] = items
  })
  return result
})

// 兼容旧逻辑（虽然应该直接用 categorizedLibraryItems）
const libraryItemsFiltered = computed(() => {
  return categorizedLibraryItems.value[activeCategory.value] || []
})

const fileInput = ref<HTMLInputElement>()
const fileAccept = computed(() => {
  const cat = activeCategory.value
  if (cat === 'texture' || cat === 'art' || cat === 'ceramic') return 'image/*'
  if (cat === 'base' || cat === 'tablet' || cat === 'vase') return '.glb,.babylon,.max'
  return '*/*'
})
const syncLoading = ref(false)

// 预览图缓存与生成队列
const previewCache = ref<Map<string, string>>(new Map())
const pendingPreviews = ref<LibraryItem[]>([])
const isProcessingQueue = ref(false)

// 处理预览图生成队列
const processPreviewQueue = async () => {
  if (isProcessingQueue.value) return
  isProcessingQueue.value = true

  try {
    while (pendingPreviews.value.length > 0) {
      // 取出一批（优先处理队列头部的，即当前分类的）
      const batch = pendingPreviews.value.splice(0, 3)

      await Promise.all(
        batch.map(async (item) => {
          if (previewCache.value.has(item.path)) return

          try {
            if (!modelPreviewGen) return
            const previewUrl = await modelPreviewGen.generatePreview(item.url)
            previewCache.value.set(item.path, previewUrl)
          } catch (e) {
            console.error(`Failed to generate preview for ${item.name}`, e)
            // 出错也标记一下，防止反复尝试？或者留空让它显示默认图
            // 这里为了避免死循环，可以设置一个空的占位
            // previewCache.value.set(item.path, '')
          }
        }),
      )

      // 给UI线程一点喘息时间
      await new Promise((resolve) => setTimeout(resolve, 16))
    }
  } finally {
    isProcessingQueue.value = false
  }
}

// 将当前分类所需的预览图加入队列
const queuePreviews = () => {
  // Use categorizedItems instead of libraryItemsFiltered
  const currentItems = categorizedLibraryItems.value[activeCategory.value] || []
  const needed = currentItems.filter((item) => {
    if (item.previewUrl) return false
    return ['glb', 'gltf'].includes(item.ext) && !previewCache.value.has(item.path)
  })

  if (needed.length === 0) return

  // 优化：将当前分类的项目排到队列最前面
  // 1. 从现有队列中移除这些项目（如果已存在）
  const remaining = pendingPreviews.value.filter((p) => !needed.some((n) => n.path === p.path))

  // 2. 将新项目放到头部
  pendingPreviews.value = [...needed, ...remaining]

  // 3. 启动处理
  processPreviewQueue()
}

// 监听素材列表变化，触发预览生成
watch(
  categorizedLibraryItems,
  () => {
    nextTick(queuePreviews)
  },
  { immediate: true, deep: true },
)

const triggerLocalAdd = () => {
  fileInput.value?.click()
}
const handleLocalFile = (e: Event) => {
  if (!authStore.user?.userId) {
    toast.error('请先登录后再上传素材')
    return
  }
  const input = e.target as HTMLInputElement
  const file = input.files && input.files[0]
  if (!file) return

  // Check file size (20MB limit)
  if (file.size > 20 * 1024 * 1024) {
    toast.error('文件大小不能超过 20MB')
    input.value = ''
    return
  }

  const displayName = window.prompt('为素材命名', file.name) || file.name
  const ext = (file.name.split('.').pop() || '').toLowerCase()
  const url = URL.createObjectURL(file)
  userLibraryItems.value.push({
    path: url,
    url,
    category: activeCategory.value,
    name: displayName,
    ext,
    source: 'user',
  })
  // 异步上传到后端 Pattern 接口
  uploadPattern(file, {
    name: displayName,
    category: activeCategory.value, // 确保这里传递的是 activeCategory.value，即 'base', 'art', 'texture' 等
    createdBy: String(authStore.user.userId),
  })
    .then(async (newId) => {
      toast.success('素材已上传到服务器')

      // 策略调整：上传成功后，不移除本地项，而是更新它
      // 这样用户能立刻看到素材，且 syncPatterns 会将其升级为远程素材
      const localItem = userLibraryItems.value.find((i) => i.path === url)
      if (localItem) {
        localItem.id = String(newId)
        // 标记为等待同步状态（可选，或者直接保留 source='user' 直到 syncPatterns 更新它）
      }

      // 强制刷新：忽略缓存，确保从服务器获取最新数据
      try {
        const freshPatterns = await getPatterns()
        // Update local state and cache
        allDbPatterns.value = freshPatterns
        try {
          localStorage.setItem(CACHE_PATTERNS_KEY, JSON.stringify(freshPatterns))
        } catch (e) {
          console.warn('Failed to cache patterns', e)
        }
        await syncPatterns(true, freshPatterns)
      } catch (e) {
        console.error('Failed to refresh patterns after upload', e)
        syncPatterns(true)
      }
    })
    .catch((err) => {
      console.error('上传素材失败', err)
      toast.error(err?.message || t('design.messages.uploadFailed'))
      // 如果上传失败，移除本地预览
      const failIdx = userLibraryItems.value.findIndex((i) => i.path === url)
      if (failIdx >= 0) userLibraryItems.value.splice(failIdx, 1)
    })
  toast.success('已添加本地素材')
  input.value = ''
}

// 从后端同步素材
const syncPatterns = async (silent?: any, sourcePatterns?: PatternVO[]) => {
  if (syncLoading.value) return
  syncLoading.value = true
  try {
    let patterns: PatternVO[] = []

    if (sourcePatterns && Array.isArray(sourcePatterns)) {
      patterns = sourcePatterns
    } else {
      patterns = await getPatterns()
      // Update local state and cache
      allDbPatterns.value = patterns
      try {
        localStorage.setItem(CACHE_PATTERNS_KEY, JSON.stringify(patterns))
      } catch (e) {
        console.warn('Failed to cache patterns', e)
      }
    }

    let added = 0
    for (const p of patterns) {
      // 使用 String() 确保 ID 类型一致进行比较
      const existingItem = userLibraryItems.value.find(
        (i) => i.path === p.imageUrl || String(i.id) === String(p.id),
      )

      // 如果已存在
      if (existingItem) {
        // 如果是本地刚刚上传的（blob url），则“升级”为远程引用
        if (existingItem.url.startsWith('blob:')) {
           const proxyUrl = `/tombstone/api/pattern/image/${p.id}`
           existingItem.path = p.imageUrl
           existingItem.url = proxyUrl
           existingItem.source = 'remote'
           existingItem.id = String(p.id)
           // 还可以更新 name, category 等，确保一致
           if (p.name) existingItem.name = p.name
           if (p.category) existingItem.category = (p.category || 'art').toLowerCase().trim()
        }
        continue
      }

      if (rawBuiltinItems.value.some((i) => i.url === p.imageUrl)) continue
      if (!p.imageUrl) continue

      // 优化：直接使用后端代理地址实现“懒加载”
      // 只有当图片真正被显示时，浏览器才会请求后端，后端再检查/下载文件
      // 这样避免了前端手动 fetch 导致的 CORS 问题和双重流量消耗
      const proxyUrl = `/tombstone/api/pattern/image/${p.id}`

      // Improve extension detection: prefer name, fallback to imageUrl, then default
      let ext = ''
      if (p.name && p.name.includes('.')) {
        ext = p.name.split('.').pop()?.toLowerCase() || ''
      }
      if (!ext || ext.length > 5 || ext.includes('/')) {
        ext = p.imageUrl.split(/[?#]/)[0].split('.').pop()?.toLowerCase() || ''
      }
      if (ext.length > 5 || ext.includes('/')) {
        ext = '' // Invalid extension
      }

      userLibraryItems.value.push({
        path: p.imageUrl, // 保持原始 OBS 路径作为唯一标识
        url: proxyUrl, // 使用代理地址作为显示地址
        category: (p.category || 'art').toLowerCase().trim(),
        name: p.name || '素材',
        ext: ext,
        id: p.id,
        source: 'remote',
      })
      added++
    }
    if (added === 0) {
      if (silent !== true) toast.info('素材已是最新')
    } else {
      toast.success(`已同步 ${added} 个新素材`)
    }
  } catch (err: any) {
    console.error('同步素材失败', err)
    toast.error(err?.message || '同步素材失败')
  } finally {
    syncLoading.value = false
  }
}

const renameMaterial = async (item: LibraryItem) => {
  const newName = window.prompt('输入新名称', item.name)?.trim()
  if (!newName || newName === item.name) return

  const oldName = item.name
  item.name = newName

  // If it has an ID (synced from backend), update it on server
  if (item.id) {
    try {
      await updatePattern({ id: item.id, name: newName })
      toast.success('已重命名素材')
    } catch (e) {
      console.error('Rename failed', e)
      item.name = oldName // Revert
      toast.error('重命名失败，请重试')
    }
  } else {
    toast.success('已重命名本地素材 (未同步)')
  }
}

const deleteMaterial = async (item: LibraryItem) => {
  if (!confirm(t('design.messages.confirmDeleteMaterial', { name: item.name }))) return

  if (item.id) {
    try {
      await deletePattern(item.id)
    } catch (e) {
      console.error('Delete failed', e)
      toast.error('删除失败，请重试')
      return
    }
  }

  const idx = userLibraryItems.value.findIndex((i) => i.path === item.path)
  if (idx >= 0) {
    userLibraryItems.value.splice(idx, 1)
    toast.success('已删除素材')
  } else {
    toast.info('内置素材不可删除')
  }
}
const isLibraryCategory = computed(() =>
  ['base', 'tablet', 'vase', 'texture', 'art', 'ceramic'].includes(activeCategory.value),
)
// const textureCache = new Map<string, THREE.Texture>()
// const textureLoader = new THREE.TextureLoader()
// const gltfLoader = new GLTFLoader()
const hasSelectedBase = ref(false)
const hasSelectedTablet = ref(false)
const baseObjectId: string | null = null
let texturePreviewJobId = 0
let texturePreviewActiveId = 0

const addMaterialToCanvas = (material: Material) => {
  console.log('Add material to canvas:', material)
  // Legacy support - for now just log
  toast.info('Legacy material adding not supported in 2D mode yet')
}

const selectTexture = async (url: string) => {
  // In 2D mode, we just update the store directly
  console.log('Applying texture:', url)
  tombstoneStore.update({ textureUrl: url })

  saveToHistory()
  toast.success('材质已应用')
}

const selectOverlayTexture = (url: string) => {
  // Check for bamboo in the URL to apply specific scaling
  const isBamboo = url.toLowerCase().includes('bamboo')
  const initialScale = isBamboo ? 0.15 : 0.25

  // Create a new overlay object
  const id = 'overlay-' + Date.now() + '-' + Math.random().toString(36).substr(2, 9)
  const newOverlay = {
    id,
    textureUrl: url,
    x: 0,
    y: 0,
    scaleX: initialScale,
    scaleY: 1.0, // Aspect ratio will be handled by the renderer
    rotation: 0,
    opacity: 1.0,
  }

  tombstoneStore.addOverlay(newOverlay)
  saveToHistory()
  toast.success('已添加表面素材')
}

const handleLibraryClick = async (tex: {
  url: string
  category: string
  ext?: string
  name?: string
  previewUrl?: string
}) => {
  const cat = tex.category.toLowerCase()
  // Robust extension detection
  let ext = (tex.ext || '').toLowerCase()
  if (!ext && tex.url) {
    try {
      const urlPath = new URL(tex.url, window.location.origin).pathname
      ext = urlPath.split('.').pop()?.toLowerCase() || ''
    } catch {
      ext = tex.url.split('.').pop()?.split('?')[0]?.toLowerCase() || ''
    }
  }

  // Fallback: check name if ext is missing or ambiguous
  if (
    tex.name &&
    (tex.name.toLowerCase().endsWith('.glb') || tex.name.toLowerCase().endsWith('.gltf'))
  ) {
    ext = 'glb'
  }

  const isImage = ['png', 'jpg', 'jpeg', 'webp', 'svg', 'gif'].includes(ext)
  const isModel = ['glb', 'gltf'].includes(ext)

  console.log('Library click:', {
    name: tex.name,
    category: cat,
    url: tex.url,
    ext: tex.ext,
    detectedExt: ext,
    isModel,
    isImage,
  })

  // Ensure URL is encoded for Chinese/spaces support
  const safeUrl = (u: string) => {
    try {
      return decodeURI(u) !== u ? u : encodeURI(u)
    } catch {
      return u
    }
  }
  const encodedUrl = safeUrl(tex.url)

  if (cat === 'texture' || cat === 'material_texture_map') return selectTexture(encodedUrl)

  // Handle Ceramic Photo
  if (cat === 'ceramic') {
    const id = 'ceramic-' + Date.now() + '-' + Math.random().toString(36).substr(2, 9)
    // Default size and shape
    const newCeramic = {
      id,
      url: encodedUrl,
      x: 0,
      y: 0,
      width: 0.12, // Default width 12cm
      height: 0.16, // Default height 16cm
      rotation: 0,
      opacity: 1,
      shape: 'oval' as const,
      borderColor: '#ffffff',
      borderWidth: 0,
    }
    tombstoneStore.addCeramicPhoto(newCeramic)
    saveToHistory()
    toast.success('已添加瓷像')
    return
  }

  // Allow any image to be added as an overlay (art, decoration, or even base/vase if they are images)
  if ((cat === 'art' || isImage) && !isModel) {
    // Do nothing here, let it fall through to the bottom handler which now handles it correctly
    // return selectOverlayTexture(encodedUrl)
  }

  // Handle GLB models
  if (isModel) {
    try {
      console.log('[Model Load] Starting GLB load:', encodedUrl, 'Has preview:', !!tex.previewUrl)
      showProgressFeedback('正在加载模型...')

      // 尝试生成适合 2D 渲染的模型预览图
      // 注意：tex.previewUrl 通常是用户上传的封面图（可能带背景/艺术效果），不适合直接用于 2D 合成
      // 所以这里我们优先尝试从 GLB 生成干净的预览图
      let imageUrl = ''

      try {
        if (!modelPreviewGen) throw new Error('Model preview generator not initialized')
        const textureUrl = tombstoneStore.config.textureUrl
        // Vase models should not have stone texture applied
        const applyTextureUrl = cat === 'vase' ? undefined : textureUrl

        // 强制生成新的预览图
        imageUrl = await modelPreviewGen.generatePreview(encodedUrl, applyTextureUrl)
        console.log('[Model Load] Generated image from GLB:', imageUrl ? 'success' : 'failed')
      } catch (e) {
        console.warn('Failed to generate preview from GLB, falling back to cover image', e)
        // 只有生成失败时才回退到封面图
        imageUrl = tex.previewUrl || ''
      }

      if (!imageUrl && tex.previewUrl) {
        imageUrl = tex.previewUrl
      }

      if (!imageUrl) {
        console.log('[Model Load] No preview URL and generation failed')
      }

      if (cat === 'base') {
        tombstoneStore.update({ baseModelUrl: encodedUrl, baseImageUrl: imageUrl })
        toast.success('已应用底座模型')
      } else if (cat === 'tablet') {
        tombstoneStore.update({ tabletModelUrl: encodedUrl, tabletImageUrl: imageUrl })
        toast.success('已应用墓碑模型')
      } else if (cat === 'vase') {
        console.log('[Model Load] Updating vase store...')
        tombstoneStore.update({ vaseModelUrl: encodedUrl, vaseImageUrl: imageUrl })
        toast.success('已添加花瓶')
      } else {
        toast.info('未知模型类型，无法应用')
      }
    } catch (e) {
      console.error('[Model Load] Failed to load model:', e)
      toast.error('模型加载失败')
    } finally {
      hideProgressFeedback()
    }
    return
  }

  // Handle image materials
  if (cat === 'art' || isImage) {
    return selectOverlayTexture(encodedUrl)
  }

  toast.info('不支持的文件类型')
}

const loadGLBModel = (tex: { url: string; category: string; name: string }) => {
  console.log('2D Mode: GLB loading disabled', tex)
}

const currentDesignId = ref<string | null>(null)
const currentDesignCreatedAt = ref<string | null>(null)
const currentDesignName = ref('未命名设计')
const currentDesignDescription = ref('')
const showRecordPanel = ref<boolean>(false)
// type DesignRecord = { id: string; name: string; description?: string; thumbnail?: string; createdAt?: string; updatedAt?: string; config?: string; status?: string }
const designRecords = ref<DesignEntity[]>([])
const recordsLoading = ref<boolean>(false)
const recordPage = ref<number>(1)
const recordSize = ref<number>(8)
const recordTotal = ref<number>(0)
const recordKeyword = ref<string>('')
const filteredUserDesigns = computed(() => {
  const kw = recordKeyword.value.toLowerCase()
  const filtered = designRecords.value.filter((d) => (d.name || '').toLowerCase().includes(kw))
  const start = (recordPage.value - 1) * recordSize.value
  return filtered.slice(start, start + recordSize.value)
})
// const loadDesignRecords = () => {
//   try {
//     const raw = localStorage.getItem('designRecords')
//     designRecords.value = raw ? JSON.parse(raw) : []
//   } catch { designRecords.value = [] }
//   recordTotal.value = designRecords.value.length
// }
// const persistDesignRecords = () => {
//   try { localStorage.setItem('designRecords', JSON.stringify(designRecords.value)) } catch {}
// }
// const addDesignRecord = (record: DesignRecord) => {
//   const idx = designRecords.value.findIndex(r => r.id === record.id)
//   if (idx >= 0) designRecords.value[idx] = { ...designRecords.value[idx], ...record }
//   else designRecords.value.unshift(record)
//   persistDesignRecords()
//   recordTotal.value = designRecords.value.length
// }
const removeDesignRecord = async (id: string) => {
  if (!confirm('确定要删除这个设计吗？')) return
  try {
    await deleteDesign(id)
    toast.success('设计已删除')
    // Refresh list
    await fetchUserDesigns({ force: true })
    // If current design is deleted, reset current?
    if (currentDesignId.value === id) {
      currentDesignId.value = null
      currentDesignName.value = '未命名设计'
    }
  } catch (e) {
    console.error('删除设计失败', e)
    toast.error('删除设计失败')
  }
}

let userDesignsFetchedAt = 0

const fetchUserDesigns = async (options?: { force?: boolean }) => {
  if (!authStore.user?.userId) {
    toast.warning('请先登录')
    return
  }
  const now = Date.now()
  const force = options?.force === true
  const scope = `${String(authStore.user.userId)}|${String(authStore.user.role)}`
  const cacheKey = `stone_design_records_cache_v1:${scope}`

  if (!force) {
    if (designRecords.value.length > 0 && now - userDesignsFetchedAt < 15_000) {
      return
    }
    try {
      const raw = localStorage.getItem(cacheKey)
      if (raw) {
        const parsed = JSON.parse(raw)
        if (
          parsed &&
          typeof parsed.t === 'number' &&
          Array.isArray(parsed.v) &&
          parsed.v.length > 0
        ) {
          if (designRecords.value.length === 0 && now - parsed.t < 5 * 60_000) {
            designRecords.value = parsed.v
            recordTotal.value = parsed.v.length
            const maxPage = Math.max(1, Math.ceil((recordTotal.value || 1) / recordSize.value))
            if (recordPage.value > maxPage) recordPage.value = maxPage
            userDesignsFetchedAt = parsed.t
          }
          if (now - parsed.t < 60_000) {
            return
          }
        }
      }
    } catch (e) {
      if (import.meta.env.DEV) console.warn(e)
    }
  }

  recordsLoading.value = designRecords.value.length === 0
  try {
    // 直接调用后端列表接口，由后端根据角色控制可见范围
    // 不传递 creatorId，以便销售员可以看到自己名下客户的设计
    const list = await listDesigns()

    // 尝试从 config 中解析 thumbnail
    designRecords.value = list.map((item) => {
      if (!item.thumbnail && item.config) {
        try {
          const cfg = JSON.parse(item.config)
          if (cfg.thumbnail) {
            return { ...item, thumbnail: cfg.thumbnail }
          }
        } catch (e) {
          // ignore
        }
      }
      return item
    })
    recordTotal.value = list.length
    userDesignsFetchedAt = now

    try {
      const slim = designRecords.value.map((d: any) => ({
        id: d.id,
        name: d.name,
        creatorId: d.creatorId,
        status: d.status,
        config: '',
        thumbnail: d.thumbnail,
        createTime: d.createTime,
        updateTime: d.updateTime,
        isTemplate: d.isTemplate,
      }))
      localStorage.setItem(cacheKey, JSON.stringify({ t: now, v: slim }))
    } catch (e) {
      if (import.meta.env.DEV) console.warn(e)
    }

    const maxPage = Math.max(1, Math.ceil((recordTotal.value || 1) / recordSize.value))
    if (recordPage.value > maxPage) recordPage.value = maxPage
  } catch (e) {
    console.error('获取设计列表失败', e)
    toast.error('获取设计列表失败')
  } finally {
    recordsLoading.value = false
  }
}

// 监听 showRecordPanel，当打开时自动刷新
watch(showRecordPanel, (val) => {
  if (val) {
    fetchUserDesigns()
  }
})
const operationProgress = ref<number>(0)
const currentOperation = ref<string>('')
const showProgress = ref<boolean>(false)
const isClearing = ref<boolean>(false)
const objectCount = computed(
  () => tombstoneStore.config.overlays.length + tombstoneStore.config.texts.length,
)

const authStore = useAuthStore()
const tombstoneStore = useTombstoneStore()
const tombstoneObjectId: string | null = null
let lastValidConfig = { height: 1.2, width: 0.6 }

// ensureTombstone and buildTombstoneGroup removed for 2D mode

const updateTombstone = () => {
  const c = tombstoneStore.config
  console.log('[Tombstone] update start', {
    height: c.height,
    width: c.width,
  })
  const h = Number.isFinite(c.height)
    ? Math.min(3, Math.max(0.4, c.height))
    : lastValidConfig.height
  const w = Number.isFinite(c.width) ? Math.min(2, Math.max(0.3, c.width)) : lastValidConfig.width

  if (h !== c.height || w !== c.width) {
    tombstoneStore.update({ height: h, width: w })
  }
  lastValidConfig = { height: h, width: w }
}

const updateVaseVisibility = (side: 'left' | 'right', visible: boolean) => {
  if (side === 'left') {
    tombstoneStore.update({ vaseLeftVisible: visible })
  } else {
    tombstoneStore.update({ vaseRightVisible: visible })
  }
}

// Merged into main onMounted below

// 计算属性
const filteredMaterials = computed(() => {
  return materials.value.filter((m) => m.category === activeCategory.value)
})

const canUndo = computed(() => historyManager?.canUndo() || false)
const canRedo = computed(() => historyManager?.canRedo() || false)

// 方法定义
const loadMaterials = async () => {
  isMaterialsLoading.value = true
  try {
    // 使用素材管理器加载素材数据
    // const loadedMaterials = await materialManager.loadMaterials()
    // materials.value = loadedMaterials
    materials.value = [] // Reset for now

    // 如果没有加载到素材，使用默认素材
    if (materials.value.length === 0) {
      materials.value = [
        { id: '1', name: '立方体', type: 'box', category: 'basic', defaultColor: '#8B7355' },
        { id: '2', name: '圆柱体', type: 'cylinder', category: 'basic', defaultColor: '#8B7355' },
        { id: '3', name: '球体', type: 'sphere', category: 'basic', defaultColor: '#8B7355' },
        {
          id: '4',
          name: '标准墓碑',
          type: 'tombstone',
          category: 'tombstone',
          defaultColor: '#A0956B',
        },
        { id: '5', name: '十字架', type: 'cross', category: 'decoration', defaultColor: '#D4C4A8' },
        { id: '6', name: '花朵', type: 'flower', category: 'decoration', defaultColor: '#E8D5B7' },
        { id: '7', name: '文字板', type: 'textplate', category: 'text', defaultColor: '#F5F5DC' },
      ]
    }

    toast.success(`成功加载 ${materials.value.length} 个素材`)
  } catch (error) {
    console.error('加载素材失败:', error)
    toast.error('素材加载失败，使用默认素材')

    // 使用默认素材
    materials.value = [
      { id: '1', name: '立方体', type: 'box', category: 'basic', defaultColor: '#8B7355' },
      { id: '2', name: '圆柱体', type: 'cylinder', category: 'basic', defaultColor: '#8B7355' },
      { id: '3', name: '球体', type: 'sphere', category: 'basic', defaultColor: '#8B7355' },
      {
        id: '4',
        name: '标准墓碑',
        type: 'tombstone',
        category: 'tombstone',
        defaultColor: '#A0956B',
      },
      { id: '5', name: '十字架', type: 'cross', category: 'decoration', defaultColor: '#D4C4A8' },
      { id: '6', name: '花朵', type: 'flower', category: 'decoration', defaultColor: '#E8D5B7' },
      { id: '7', name: '文字板', type: 'textplate', category: 'text', defaultColor: '#F5F5DC' },
    ]
  } finally {
    isMaterialsLoading.value = false
  }
}

const handleDragStart = (event: DragEvent, material: Material) => {
  console.log('开始拖拽素材:', material.name, '类型:', material.type)
  if (event.dataTransfer) {
    event.dataTransfer.setData('text/plain', JSON.stringify(material))
    event.dataTransfer.effectAllowed = 'copy'
    event.dataTransfer.dropEffect = 'copy'

    // 添加拖拽时的视觉反馈
    const target = event.target as HTMLElement
    if (target) {
      target.classList.add('dragging')
    }
  }
}

const handleDragOver = (event: DragEvent) => {
  event.preventDefault()
  event.dataTransfer!.dropEffect = 'copy'
  isDragOver.value = true
}

const handleDragEnter = (event: DragEvent) => {
  event.preventDefault()
  isDragOver.value = true
}

const handleDragLeave = (event: DragEvent) => {
  // 检查是否真的离开了画布区域
  const rect = canvasContainer.value?.getBoundingClientRect()
  if (rect) {
    const x = event.clientX
    const y = event.clientY
    const isOutside = x < rect.left || x > rect.right || y < rect.top || y > rect.bottom
    if (isOutside) {
      isDragOver.value = false
    }
  }
}

const handleDrop = (event: DragEvent) => {
  event.preventDefault()
  isDragOver.value = false

  const data = event.dataTransfer?.getData('text/plain')
  if (!data) return

  try {
    const parsed = JSON.parse(data)
    if (parsed.kind === 'library') {
      handleLibraryClick(parsed)
    } else if (parsed.category === 'texture' || parsed.category === 'material_texture_map') {
      // Fallback for non-library items if any
      console.log('Dropped material item', parsed)
    }
  } catch (e) {
    console.error('Drop parse error', e)
  }
}

// 3D Object manipulation functions removed for 2D mode

const showProgressFeedback = (operation: string, progress: number = 0) => {
  currentOperation.value = operation
  operationProgress.value = progress
  showProgress.value = true
}

const hideProgressFeedback = () => {
  showProgress.value = false
  currentOperation.value = ''
  operationProgress.value = 0
}

const updateProgress = (progress: number) => {
  operationProgress.value = Math.min(100, Math.max(0, progress))
}

const showSuccessFeedback = (message: string) => {
  toast.success(message, {
    position: 'top-right',
    autoClose: 3000,
    hideProgressBar: false,
    closeOnClick: true,
    pauseOnHover: true,
  })
}

const showErrorFeedback = (message: string) => {
  toast.error(message, {
    position: 'top-right',
    autoClose: 5000,
    hideProgressBar: false,
    closeOnClick: true,
    pauseOnHover: true,
  })
}

const showInfoFeedback = (message: string) => {
  toast.info(message, {
    position: 'top-right',
    autoClose: 3000,
    hideProgressBar: false,
    closeOnClick: true,
    pauseOnHover: true,
  })
}

// 键盘快捷键处理
const handleKeyboardShortcuts = (event: KeyboardEvent) => {
  // 忽略输入框中的快捷键
  const target = event.target as HTMLElement
  if (target && (target.tagName === 'INPUT' || target.tagName === 'TEXTAREA')) {
    return
  }

  // Ctrl+Z 撤销
  if ((event.ctrlKey || event.metaKey) && event.key === 'z' && !event.shiftKey) {
    event.preventDefault()
    if (canUndo.value) {
      undo()
      showInfoFeedback('已回退到上一步')
    }
    return
  }

  // Ctrl+Y 重做 或 Ctrl+Shift+Z
  if (
    (event.ctrlKey || event.metaKey) &&
    (event.key === 'y' || (event.key === 'z' && event.shiftKey))
  ) {
    event.preventDefault()
    if (canRedo.value) {
      redo()
      showInfoFeedback('已前进到下一步')
    }
    return
  }

  // Ctrl+S 保存设计
  if ((event.ctrlKey || event.metaKey) && event.key.toLowerCase() === 's') {
    event.preventDefault()
    if (!isSaving.value) {
      showInfoFeedback('开始保存设计')
      saveDesign()
    }
    return
  }

  // Delete 键删除选中对象
  if (event.key === 'Delete' || event.key === 'Backspace') {
    // 2D mode selection check
    if (tombstoneStore.selectedOverlayId) {
      event.preventDefault()
      tombstoneStore.removeOverlay(tombstoneStore.selectedOverlayId)
      showInfoFeedback('已删除选中的素材')
      return
    }
    if (tombstoneStore.selectedTextId) {
      event.preventDefault()
      tombstoneStore.removeText(tombstoneStore.selectedTextId)
      showInfoFeedback('已删除选中的文字')
      return
    }
  }

  // Delete 键清除画布（当没有选中对象时）
  if (
    event.key === 'Delete' &&
    !tombstoneStore.selectedOverlayId &&
    !tombstoneStore.selectedTextId
  ) {
    // event.preventDefault()
    // clearCanvas() // Optional: Enable if desired
    return
  }

  // Ctrl+Delete 强制清除画布
  if ((event.ctrlKey || event.metaKey) && event.key === 'Delete') {
    event.preventDefault()
    clearCanvas()
    return
  }
}

const undo = () => {
  console.log('执行撤销操作')
  if (!canUndo.value) {
    console.log('无法撤销 - 历史记录为空')
    return
  }

  // 使用历史管理器执行撤销
  const previousState = historyManager.undo()
  console.log('撤销返回的状态:', previousState)
}

const redo = () => {
  console.log('执行重做操作')
  if (!canRedo.value) {
    console.log('无法重做 - 历史记录已到最后')
    return
  }

  // 使用历史管理器执行重做
  const nextState = historyManager.redo()
  console.log('重做返回的状态:', nextState)
}

const clearCanvas = async () => {
  console.log('执行清除画布操作')

  // 显示确认对话框
  if (!confirm(t('design.messages.confirmClearCanvas'))) {
    return
  }

  isClearing.value = true

  try {
    // 记录当前状态用于撤销
    // In 2D mode, clearing means resetting the store config
    const oldConfig = JSON.parse(JSON.stringify(tombstoneStore.config))

    tombstoneStore.reset()

    // Add state to history
    historyManager.addState({
      type: 'clear_canvas',
      data: { tombstoneConfig: oldConfig },
      description: '清除画布',
    })

    showSuccessFeedback('画布已清除')
  } catch (error) {
    console.error('清除画布失败:', error)
    showErrorFeedback('清除画布失败，请重试')
  } finally {
    isClearing.value = false
  }
}

const restoreFromHistory = (objects: any[]) => {
  // Legacy 3D restore - unused in 2D mode
  console.warn('restoreFromHistory called in 2D mode (ignored)')
}

const saveToHistory = () => {
  if (!historyManager) {
    console.warn('历史管理器未初始化')
    return
  }

  // 保存当前场景状态到历史记录
  const currentState = {
    type: 'scene_update',
    description: '设计更新',
    data: {
      designName: currentDesignName.value,
      designDescription: currentDesignDescription.value,
      tombstoneConfig: JSON.parse(JSON.stringify(tombstoneStore.config)),
    },
  }

  historyManager.addState(currentState)
}

// 递归优化数值精度（保留4位小数）
const optimizeForSave = (obj: any): any => {
  if (typeof obj === 'number') {
    return Number(obj.toFixed(4))
  }
  if (Array.isArray(obj)) {
    return obj.map((item) => optimizeForSave(item))
  }
  if (obj && typeof obj === 'object') {
    const newObj: any = {}
    for (const key in obj) {
      newObj[key] = optimizeForSave(obj[key])
    }
    return newObj
  }
  return obj
}

const createNewDesign = () => {
  if (objectCount.value > 0 && !confirm(t('design.messages.confirmNewDesign'))) {
    return
  }
  currentDesignId.value = null
  currentDesignCreatedAt.value = null
  currentDesignName.value = '未命名设计'
  currentDesignDescription.value = ''
  tombstoneStore.reset()
  historyManager.clear()
  saveToHistory()
  showSuccessFeedback('已新建设计')
}

const saveAsNewDesign = async () => {
  if (isSaving.value) return

  // 临时保存当前ID
  const originalId = currentDesignId.value
  const originalCreatedAt = currentDesignCreatedAt.value
  // 清空ID以触发新建逻辑
  currentDesignId.value = null
  currentDesignCreatedAt.value = null
  // 自动添加副本后缀（可选，用户也可手动改）
  if (!currentDesignName.value.includes('(副本)')) {
    currentDesignName.value += ' (副本)'
  }

  await saveDesign()

  // 如果保存失败（ID仍为空），恢复原ID？
  // saveDesign 成功会将 currentDesignId 设置为新ID。
  // 如果失败，它保持 null。
  // 这里可能需要更精细的错误处理，但简单起见，如果失败了，用户可能还在"新建"状态，或者我们可以恢复。
  if (!currentDesignId.value) {
    currentDesignId.value = originalId
    currentDesignCreatedAt.value = originalCreatedAt
    // 恢复名字？
    currentDesignName.value = currentDesignName.value.replace(' (副本)', '')
  }
}

const saveDesign = async () => {
  if (isSaving.value) return
  if (!authStore.user?.userId) {
    toast.error('请先登录后再保存设计')
    return
  }

  isSaving.value = true
  showProgressFeedback('正在保存设计', 0)

  try {
    const existingRecord = currentDesignId.value
      ? designRecords.value.find((r) => r.id === currentDesignId.value)
      : null

    // Generate thumbnail from 2D preview
    // Use JPEG with 0.6 quality to reduce size (PNG can be too large for DB)
    let thumbnail = ''
    try {
      // Use lower quality and potentially resize if needed in getDataURL
      thumbnail = preview2d.value?.getDataURL('image/jpeg', 0.5) || ''
    } catch (e) {
      console.error('Failed to generate thumbnail', e)
    }

    // Prepare design data (store config only)
    // 优化：移除生成的Base64图片数据，只保留模型和材质引用，减小JSON体积方便大模型训练
    const { baseImageUrl, tabletImageUrl, vaseImageUrl, ...leanConfig } = tombstoneStore.config

    // 进一步优化：数值精度保留4位小数
    const optimizedConfig = optimizeForSave(leanConfig)

    const designData = {
      name: currentDesignName.value || '未命名设计',
      description: currentDesignDescription.value || '',
      thumbnail, // Saved for order export
      metadata: {
        version: '2.0', // New 2D version
        createdAt:
          currentDesignCreatedAt.value || existingRecord?.createTime || new Date().toISOString(),
        tombstoneConfig: optimizedConfig,
      },
    }

    updateProgress(50)
    console.log('保存设计数据:', designData)

    const configStr = JSON.stringify(designData)

    if (currentDesignId.value) {
      // Update existing
      await updateDesign({
        id: currentDesignId.value,
        name: designData.name,
        status: 'draft',
        config: configStr,
      })
      showSuccessFeedback('设计更新成功！')
    } else {
      // Create new
      const payload: SaveDesignDTO = {
        name: designData.name,
        creatorId: String(authStore.user.userId),
        status: 'draft',
        config: configStr,
      }
      const newId = await saveDesignAPI(payload)
      currentDesignId.value = String(newId)
      showSuccessFeedback('设计保存成功！')
    }

    // Refresh list if panel is open or just to keep sync
    if (showRecordPanel.value) {
      await fetchUserDesigns({ force: true })
    }

    updateProgress(100)
  } catch (error) {
    console.error('保存失败:', error)
    showErrorFeedback(error instanceof Error ? error.message : '保存失败，请重试')
  } finally {
    isSaving.value = false
    hideProgressFeedback()
  }
}

const generateOrder = async () => {
  console.log('[generateOrder] Starting generation...')
  try {
    // Always save/update before generating to ensure latest data is used
    await saveDesign()
    console.log('[generateOrder] Save completed. currentDesignId:', currentDesignId.value)

    if (currentDesignId.value) {
      console.log(
        '[generateOrder] Pushing route to OrderDetail with designId:',
        currentDesignId.value,
      )
      // Use string path to avoid any params matching issues
      let path = `/orders/create?designId=${currentDesignId.value}`
      if (selectedSalespersonId.value) {
        path += `&salespersonId=${selectedSalespersonId.value}`
      }
      await router.push(path)
      console.log('[generateOrder] Route push completed.')
    } else {
      console.error('[generateOrder] No currentDesignId after save!')
      toast.error('生成订单失败：无法获取设计ID')
    }
  } catch (e) {
    console.error('[generateOrder] Error:', e)
    toast.error('生成订单出错')
  }
}

const changeView = async (view: 'front' | 'left' | 'right' | 'top', force = false) => {
  if (!force && currentView.value === view) return
  currentView.value = view

  if (!modelPreviewGen) return

  if (!force) showProgressFeedback('正在切换视角...', 0)
  try {
    modelPreviewGen.setView(view)

    // Regenerate all present models
    const { baseModelUrl, tabletModelUrl, vaseModelUrl, textureUrl } = tombstoneStore.config
    const updates: any = {}
    const tasks: Promise<void>[] = []

    if (baseModelUrl) {
      tasks.push(
        modelPreviewGen.generatePreview(baseModelUrl, textureUrl).then((img) => {
          updates.baseImageUrl = img
        }),
      )
    }
    if (tabletModelUrl) {
      tasks.push(
        modelPreviewGen.generatePreview(tabletModelUrl, textureUrl).then((img) => {
          updates.tabletImageUrl = img
        }),
      )
    }
    if (vaseModelUrl) {
      tasks.push(
        modelPreviewGen.generatePreview(vaseModelUrl, undefined).then((img) => {
          updates.vaseImageUrl = img
        }),
      )
    }

    await Promise.all(tasks)

    if (Object.keys(updates).length > 0) {
      tombstoneStore.update(updates)
    }
  } catch (e) {
    console.error('Failed to change view', e)
    // toast.error('切换视角失败')
  } finally {
    if (!force) hideProgressFeedback()
  }
}

// 恢复可能被移除的生成图片
const restoreGeneratedImages = async (config: typeof tombstoneStore.config) => {
  if (!config.textureUrl) return

  const tasks: Promise<void>[] = []

  if (config.baseModelUrl && !config.baseImageUrl) {
    tasks.push(
      (async () => {
        try {
          if (!modelPreviewGen) return
          const img = await modelPreviewGen.generatePreview(
            config.baseModelUrl!,
            config.textureUrl!,
          )
          tombstoneStore.update({ baseImageUrl: img })
        } catch (e) {
          console.error('Restoring base image failed', e)
        }
      })(),
    )
  }

  if (config.tabletModelUrl && !config.tabletImageUrl) {
    tasks.push(
      (async () => {
        try {
          if (!modelPreviewGen) return
          const img = await modelPreviewGen.generatePreview(
            config.tabletModelUrl!,
            config.textureUrl!,
          )
          tombstoneStore.update({ tabletImageUrl: img })
        } catch (e) {
          console.error('Restoring tablet image failed', e)
        }
      })(),
    )
  }

  if (config.vaseModelUrl && !config.vaseImageUrl) {
    tasks.push(
      (async () => {
        try {
          if (!modelPreviewGen) return
          // Do not apply texture to vase
          const img = await modelPreviewGen.generatePreview(config.vaseModelUrl!, undefined)
          tombstoneStore.update({ vaseImageUrl: img })
        } catch (e) {
          console.error('Restoring vase image failed', e)
        }
      })(),
    )
  }

  if (tasks.length > 0) {
    showProgressFeedback('正在恢复设计预览...', 0)
    try {
      await Promise.all(tasks)
    } finally {
      hideProgressFeedback()
    }
  }
}

// 打开设计记录
const openDesign = async (designId: string) => {
  try {
    showProgressFeedback('正在加载设计', 10)

    let record = designRecords.value.find((r) => r.id === designId)
    // 始终获取详情，确保包含 config
    if (!record || !record.config) {
      record = await getDesignById(designId)
      const idx = designRecords.value.findIndex((r) => r.id === designId)
      if (idx >= 0) {
        designRecords.value[idx] = { ...designRecords.value[idx], ...record }
      }
    }
    if (!record?.config) throw new Error('未找到该设计的配置数据')

    const vo = JSON.parse(record.config)
    currentDesignId.value = record.id
    currentDesignCreatedAt.value = record.createTime
    currentDesignName.value = vo.name || record.name
    currentDesignDescription.value = vo.description || ''

    const meta: any = vo.metadata || {}
    if (meta.tombstoneConfig) {
      // 先更新配置
      tombstoneStore.update(meta.tombstoneConfig)
      // 兼容旧资源路径：将旧文件名映射为新的英文文件名
      const cfg = { ...tombstoneStore.config }
      const decode = (u?: string) => {
        try {
          return u ? decodeURI(u) : u
        } catch {
          return u
        }
      }
      const normalizeTablet = (u?: string) => {
        const d = decode(u) || ''
        if (!d) return u
        if (d.includes('Tablet/Flat Top _'))
          return '/design_material_library/Tablet/Flat_Top_Standard.glb'
        if (d.includes('Tablet/Oval Top _'))
          return '/design_material_library/Tablet/Oval_Top_Standard.glb'
        if (d.includes('Tablet/Serp Top _'))
          return '/design_material_library/Tablet/Serp_Top_Standard.glb'
        return u
      }
      cfg.tabletModelUrl = normalizeTablet(cfg.tabletModelUrl)
      tombstoneStore.update(cfg)
      await restoreGeneratedImages(tombstoneStore.config)
      saveToHistory()
    } else {
      toast.warn('此设计可能包含旧版数据，部分内容可能无法显示')
    }

    showRecordPanel.value = false
    updateProgress(100)
    showSuccessFeedback('设计加载成功！')
    return
  } catch (error) {
    console.error('加载失败:', error)
    showErrorFeedback(error instanceof Error ? error.message : '加载失败，请重试')
  } finally {
    hideProgressFeedback()
  }
}

// 生命周期
onMounted(async () => {
  // Handle Basic Info from query params
  if (
    route.query.deceasedName ||
    route.query.birthDate ||
    route.query.deathDate ||
    route.query.epitaph
  ) {
    const name = (route.query.deceasedName as string) || ''
    const birth = (route.query.birthDate as string) || ''
    const death = (route.query.deathDate as string) || ''
    const epitaph = (route.query.epitaph as string) || ''

    let content = ''
    if (name) content += name + '\n'
    if (birth || death) content += `${birth} - ${death}\n`
    if (epitaph) content += epitaph

    if (content.trim()) {
      // Only add if texts are empty to avoid overwriting or duplicating on reload if persistence worked
      if (tombstoneStore.config.texts.length === 0) {
        tombstoneStore.addText({
          id: 'text-' + Date.now(),
          content: content.trim(),
          fontFamily: 'serif',
          fontSize: 6,
          color: '#000000',
          opacity: 1,
          align: 'center',
          lineHeight: 1.2,
          fontWeight: 'bold',
          fontStyle: 'normal',
          underline: false,
          x: 0,
          y: 0,
          rotation: 0,
        })
      }
    }
    // Remove query params
    router.replace({ path: route.path, query: {} })
  }

  try {
    // Check salesperson first
    await checkSalesperson()

    // 优先加载基础数据
    await loadBranches()
    loadDbPatterns()
  } catch (e) {
    console.error('Initial data load failed', e)
  }
  // syncPatterns(true) - Handled by loadDbPatterns
  try {
    modelPreviewGen = new ModelPreviewGenerator(512, 512)
  } catch (e) {
    console.error('Failed to initialize ModelPreviewGenerator', e)
    toast.error('3D预览功能初始化失败，可能导致部分预览图无法显示')
  }

  // 初始触发预览生成（因为watch immediate可能在modelPreviewGen初始化前运行并跳过）
  if (modelPreviewGen) {
    queuePreviews()
    // 强制重置为正视图，防止加载旧的非正视图预览图
    changeView('front', true)
  }

  // loadDesignRecords()
  // 设置默认文本颜色为红色（仅在设计界面打开时）
  tombstoneStore.update({ textColor: '#ff0000' })

  // Ensure tombstone config is valid
  updateTombstone()

  saveToHistory() // 初始化历史记录

  // 添加键盘事件监听
  document.addEventListener('keydown', handleKeyboardShortcuts)

  // 监听画布容器尺寸变化 + 防抖，确保渲染区域不为空白
  if (canvasContainer.value && 'ResizeObserver' in window) {
    const resizeFn = debounce((rect: DOMRectReadOnly) => {
      const w = Math.max(1, Math.floor(rect.width))
      const h = Math.max(1, Math.floor(rect.height))
      console.log('[Resize] canvas', { w, h })
    }, 50)
    const ro = new (window as any).ResizeObserver((entries: any[]) => {
      for (const entry of entries) {
        resizeFn(entry.contentRect)
      }
    })
    ro.observe(canvasContainer.value)
    ;(window as any).__design_ro__ = ro
  }

  // 监听墓碑参数变化
  watch(
    () => tombstoneStore.config,
    async (newConfig, oldConfig) => {
      // Check if texture URL changed
      if (newConfig.textureUrl !== oldConfig?.textureUrl) {
        const textureUrl = newConfig.textureUrl
        if (textureUrl) {
          const jobId = ++texturePreviewJobId
          texturePreviewActiveId = jobId
          showProgressFeedback('正在应用材质...')
          try {
            if (!modelPreviewGen) throw new Error('Model preview generator not initialized')
            // Update Base if exists
            if (newConfig.baseModelUrl) {
              const baseImg = await modelPreviewGen.generatePreview(
                newConfig.baseModelUrl,
                textureUrl,
              )
              if (texturePreviewActiveId !== jobId) return
              tombstoneStore.update({ baseImageUrl: baseImg })
            }
            // Update Tablet if exists
            if (newConfig.tabletModelUrl) {
              const tabletImg = await modelPreviewGen.generatePreview(
                newConfig.tabletModelUrl,
                textureUrl,
              )
              if (texturePreviewActiveId !== jobId) return
              tombstoneStore.update({ tabletImageUrl: tabletImg })
            }
            // Update Vase if exists
            // Vase should not have texture applied
            // if (newConfig.vaseModelUrl) { ... }
          } catch (e) {
            console.error('Failed to apply texture', e)
          } finally {
            if (texturePreviewActiveId === jobId) {
              hideProgressFeedback()
            }
          }
        }
      }

      updateTombstone()
      debouncedSaveToHistory()
    },
    { deep: true },
  )

})

onUnmounted(() => {
  try {
    document.removeEventListener('keydown', handleKeyboardShortcuts)
  } catch (e) {
    if (import.meta.env.DEV) console.error(e)
  }

  try {
    modelPreviewGen?.dispose()
  } catch (e) {
    if (import.meta.env.DEV) console.error(e)
  }

  try {
    historyManager?.clear()
  } catch (e) {
    if (import.meta.env.DEV) console.error(e)
  }

  try {
    const ro = (window as any).__design_ro__
    ro?.disconnect?.()
    ;(window as any).__design_ro__ = null
  } catch (e) {
    if (import.meta.env.DEV) console.error(e)
  }
})

// 性能优化：防抖处理高频操作
const debouncedSaveToHistory = debounce(saveToHistory, 300)

// 防抖函数实现
function debounce<T extends (...args: any[]) => any>(func: T, wait: number): T {
  let timeout: NodeJS.Timeout | null = null
  return ((...args: Parameters<T>) => {
    if (timeout) clearTimeout(timeout)
    timeout = setTimeout(() => func(...args), wait)
  }) as T
}
</script>

<style scoped>
.toolbar-menu-btn:hover {
  background-color: rgba(0, 0, 0, 0.05) !important;
}

/**
 * 设计页面整体布局
 */
.design-page {
  height: 100%;
  display: flex;
  flex-direction: column;
  background-color: var(--bg-secondary);
  position: relative;
}

/**
 * 进度条覆盖层
 */
.progress-overlay {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.5);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 1000;
  backdrop-filter: blur(5px);
}

.progress-container {
  background: white;
  padding: 24px;
  border-radius: 8px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.3);
  min-width: 300px;
  text-align: center;
}

.progress-bar {
  width: 100%;
  height: 8px;
  background: #e0e0e0;
  border-radius: 4px;
  overflow: hidden;
  margin-bottom: 12px;
}

.progress-fill {
  height: 100%;
  background: linear-gradient(90deg, var(--primary-color), var(--primary-hover));
  border-radius: 4px;
  transition: width 0.3s ease;
}

.progress-text {
  margin: 0;
  font-size: 14px;
  color: var(--text-secondary);
}

/**
 * 顶部工具栏
 */
.toolbar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  padding: 4px 16px;
  border-bottom: 1px solid var(--border-color);
  background: var(--bg-primary);
  flex: 0 0 auto;
}

.toolbar-left {
  flex: 1;
}

.page-title {
  font-size: 20px;
  font-weight: 600;
  color: var(--text-primary);
  margin: 0;
}

.design-info {
  display: flex;
  flex-direction: column;
  gap: 8px;
  margin-left: 16px;
}

.design-name-input,
.design-description-input {
  padding: 6px 12px;
  border: 1px solid var(--border-color);
  border-radius: 4px;
  background: var(--bg-primary);
  color: var(--text-primary);
  font-size: 14px;
  width: 200px;
}

.design-name-input:focus,
.design-description-input:focus {
  outline: none;
  border-color: var(--primary-color);
}

.toolbar-center {
  display: flex;
  align-items: center;
  gap: 16px;
}

.history-controls {
  display: flex;
  gap: 8px;
}

.history-controls .btn-warning {
  background: linear-gradient(135deg, #ff9800, #f57c00);
  border: none;
  color: white;
  padding: 8px 16px;
  border-radius: 6px;
  font-size: 14px;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.2s ease;
  display: flex;
  align-items: center;
  gap: 6px;
  box-shadow: 0 2px 4px rgba(255, 152, 0, 0.3);
}

.history-controls .btn-warning:hover:not(:disabled) {
  background: linear-gradient(135deg, #f57c00, #e65100);
  transform: translateY(-1px);
  box-shadow: 0 4px 8px rgba(255, 152, 0, 0.4);
}

.history-controls .btn-warning:active:not(:disabled) {
  transform: translateY(0);
  box-shadow: 0 2px 4px rgba(255, 152, 0, 0.3);
}

.history-controls .btn-warning:disabled {
  background: #ccc;
  cursor: not-allowed;
  opacity: 0.6;
  box-shadow: none;
}

.history-controls .btn-warning svg {
  width: 16px;
  height: 16px;
  fill: currentColor;
}

.toolbar-right {
  display: flex;
  align-items: center;
  gap: 12px;
}

/**
 * 按钮样式
 */
.btn {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  padding: 8px 16px;
  border: 1px solid var(--border-color);
  border-radius: 6px;
  background: var(--bg-primary);
  color: var(--text-primary);
  font-size: 14px;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.2s ease;
}

.btn:hover:not(:disabled) {
  background: var(--bg-hover);
  border-color: var(--border-hover);
}

.btn:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

.btn-primary {
  background: var(--primary-color);
  border-color: var(--primary-color);
  color: white;
}

.btn-primary:hover:not(:disabled) {
  background: var(--primary-hover);
  border-color: var(--primary-hover);
}

.btn-secondary {
  background: transparent;
}

.btn-info {
  background: #17a2b8;
  border-color: #17a2b8;
  color: white;
}

.btn-info:hover:not(:disabled) {
  background: #138496;
  border-color: #138496;
}

.btn-success {
  background: #28a745;
  border-color: #28a745;
  color: white;
}

.btn-success:hover:not(:disabled) {
  background: #218838;
  border-color: #218838;
}

.btn-icon {
  padding: 8px;
  width: 36px;
  height: 36px;
  justify-content: center;
}

/**
 * 预览图加载中样式
 */
.preview-loading {
  width: 100%;
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #f5f5f5;
}

.loading-spinner-small {
  width: 20px;
  height: 20px;
  border: 2px solid #e0e0e0;
  border-top-color: var(--primary-color);
  border-radius: 50%;
  animation: spin 1s linear infinite;
}

@keyframes spin {
  to {
    transform: rotate(360deg);
  }
}

.btn-small {
  padding: 6px 12px;
  font-size: 12px;
}

.btn-small.active {
  background: var(--primary-color);
  color: white;
  border-color: var(--primary-color);
}

/**
 * 设计工作区
 */
.design-workspace {
  flex: 1;
  display: grid;
  /* grid-template-columns set via style binding */
  grid-template-rows: 100%;
  gap: 0;
  margin: 0;
  padding: 0;
  min-height: 0;
  overflow: hidden;
}

/**
 * 素材库面板
 */
.material-library {
  background: var(--bg-primary);
  border-right: 1px solid var(--border-color);
  display: flex;
  flex-direction: column;
  position: relative;
}

.resize-handle {
  position: absolute;
  top: 0;
  right: 0;
  width: 6px;
  height: 100%;
  cursor: col-resize;
  background: transparent;
  z-index: 100;
  transition: background 0.2s;
}

.resize-handle:hover,
.resize-handle:active {
  background: rgba(0, 0, 0, 0.1);
}

.panel-header {
  padding: 8px 12px;
  border-bottom: 1px solid var(--border-color);
  display: flex;
  align-items: center;
  gap: 8px;
}

.panel-header h3 {
  margin: 0;
  font-size: 16px;
  font-weight: 600;
  color: var(--text-primary);
  flex: 1;
}

.panel-content {
  flex: 1;
  overflow-y: auto;
  padding: 8px 12px;
}

/**
 * 素材分类标签
 */
.material-categories {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  margin-bottom: 16px;
}

.category-tab {
  padding: 6px 12px;
  border: 1px solid #d0c2a8;
  border-radius: 14px;
  background: #f9f5ec;
  color: #5d5642;
  font-size: 12px;
  cursor: pointer;
  transition: all 0.2s ease;
}

.category-tab:hover {
  background: #f3e6d3;
}

.category-tab.active {
  background: #fdf7ec;
  color: #3c3528;
  border-color: #c6b798;
  box-shadow: inset 0 0 0 1px #b2a382;
}

/**
 * 素材列表
 */
.material-list {
  flex: 1;
  overflow-y: auto;
}

.material-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 12px;
}

/**
 * 素材加载状态
 */
.material-loading {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  height: 200px;
  text-align: center;
}

.material-loading .loading-spinner {
  width: 32px;
  height: 32px;
  border: 3px solid #d0c2a8;
  border-top: 3px solid #8b7355;
  border-radius: 50%;
  animation: spin 1s linear infinite;
  margin-bottom: 12px;
}

.material-loading p {
  color: var(--text-secondary);
  font-size: 14px;
  margin: 0;
}

.material-actions {
  display: flex;
  gap: 6px;
  margin-top: 8px;
}

.action-btn {
  padding: 4px 8px;
  border: 1px solid #c8b79b;
  background: #f7efde;
  color: #4b4433;
  border-radius: 6px;
  font-size: 12px;
  cursor: pointer;
  transition: all 0.2s ease;
}

.action-btn:hover {
  background: #efe2c8;
}

.action-btn.danger {
  border-color: #d9a7a7;
  background: #fbeaea;
  color: #7a3a3a;
}

.action-btn.danger:hover {
  background: #f5d5d5;
}

.square-sync-btn {
  width: 72px;
  height: 32px;
  border-radius: 10px;
  border: 1px solid #c8b79b;
  background: linear-gradient(135deg, #f6ead8, #e9dcc5);
  color: #4b4433;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.2s ease;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.06);
}

.square-sync-btn:hover:not(:disabled) {
  transform: translateY(-1px);
  box-shadow: 0 4px 8px rgba(0, 0, 0, 0.08);
}

.square-sync-btn:disabled {
  opacity: 0.6;
  cursor: not-allowed;
}

/**
 * 素材空状态
 */
.material-empty {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  height: 200px;
  text-align: center;
}

.material-empty .empty-icon {
  margin-bottom: 12px;
  opacity: 0.5;
}

.material-empty p {
  color: var(--text-secondary);
  font-size: 14px;
  margin: 0;
}

.material-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 12px;
  border: 1px solid var(--border-color);
  border-radius: 8px;
  background: var(--bg-secondary);
  cursor: pointer;
  transition: all 0.2s ease;
}

.material-item:hover {
  background: var(--bg-hover);
  border-color: var(--border-hover);
  transform: translateY(-2px);
}

.material-item.dragging {
  opacity: 0.5;
  transform: rotate(5deg);
}

.material-preview {
  width: 80px;
  height: 80px;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-bottom: 8px;
  border-radius: 4px;
  background: #888888;
  overflow: hidden;
  box-shadow: inset 0 0 10px rgba(0, 0, 0, 0.1);
}

.material-preview img {
  width: 100%;
  height: 100%;
  object-fit: contain;
  filter: drop-shadow(0 4px 6px rgba(0, 0, 0, 0.3));
}

.material-placeholder {
  width: 100%;
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 24px;
  font-weight: bold;
  color: var(--text-tertiary);
  background: linear-gradient(135deg, var(--bg-hover) 0%, var(--bg-secondary) 100%);
}

.material-info {
  text-align: center;
}

.material-name {
  display: block;
  font-size: 12px;
  font-weight: 500;
  color: var(--text-primary);
  margin-bottom: 2px;
}

.material-type {
  display: block;
  font-size: 10px;
  color: var(--text-secondary);
}

/**
 * 画布区域
 */
.canvas-area {
  display: flex;
  flex-direction: column;
  background: var(--bg-secondary);
  grid-column: 2;
  overflow: hidden;
  position: relative;
}

/* 画布顶部栏已移除 */

.canvas-controls {
  display: flex;
  align-items: center;
  gap: 12px;
}

.canvas-status {
  display: flex;
  align-items: center;
  gap: 16px;
  margin-left: auto;
}

.status-item {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 12px;
  color: #666;
}

.status-dot {
  width: 8px;
  height: 8px;
  border-radius: 50%;
  background-color: #ccc;
  transition: background-color 0.3s ease;
}

.status-item.active .status-dot {
  background-color: #4caf50;
  animation: pulse 2s infinite;
}

.status-item.warning {
  color: #ff9800;
}

@keyframes pulse {
  0% {
    opacity: 1;
  }
  50% {
    opacity: 0.5;
  }
  100% {
    opacity: 1;
  }
}

.parameters-panel {
  background: var(--bg-primary);
  border-left: 1px solid var(--border-color);
  display: flex;
  flex-direction: column;
  overflow: hidden;
  grid-column: 3;
}

/**
 * 画布容器
 */
.canvas-container {
  flex: 1;
  position: relative;
  overflow: hidden;
  background: linear-gradient(135deg, var(--bg-secondary) 0%, var(--bg-tertiary) 100%);
  margin-top: 0;
}

.canvas-element {
  width: 100%;
  height: 100%;
  display: block;
}

.floating-clear {
  position: absolute;
  top: 8px;
  right: 8px;
  z-index: 10;
  padding: 6px 12px;
}

.view-controls {
  position: absolute;
  top: 8px;
  left: 50%;
  transform: translateX(-50%);
  z-index: 10;
  display: flex;
  gap: 8px;
  background: rgba(0, 0, 0, 0.5);
  padding: 4px;
  border-radius: 8px;
  backdrop-filter: blur(4px);
}

.view-btn {
  background: transparent;
  border: 1px solid rgba(255, 255, 255, 0.3);
  color: rgba(255, 255, 255, 0.8);
  padding: 4px 12px;
  border-radius: 4px;
  font-size: 12px;
  cursor: pointer;
  transition: all 0.2s;
}

.view-btn:hover {
  background: rgba(255, 255, 255, 0.2);
  color: white;
}

.view-btn.active {
  background: var(--primary-color);
  border-color: var(--primary-color);
  color: white;
}

/**
 * 性能统计面板
 */
.performance-stats {
  position: absolute;
  top: 16px;
  right: 16px;
  background: rgba(0, 0, 0, 0.8);
  color: white;
  border-radius: 8px;
  padding: 12px;
  min-width: 200px;
  z-index: 20;
  font-size: 12px;
  backdrop-filter: blur(10px);
}

.stats-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 8px;
  font-weight: 600;
}

.stats-close {
  background: none;
  border: none;
  color: white;
  font-size: 16px;
  cursor: pointer;
  padding: 0;
  width: 20px;
  height: 20px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 4px;
}

.stats-close:hover {
  background: rgba(255, 255, 255, 0.1);
}

.stats-content {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.stat-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.stat-item label {
  color: #ccc;
  min-width: 60px;
}

.stat-item span {
  font-family: monospace;
  color: #4caf50;
  font-weight: 600;
}

/**
 * 拖拽悬停状态
 */
.canvas-container.drag-over {
  border: 2px dashed var(--primary-color);
  background: rgba(var(--primary-color-rgb), 0.1);
}

.drag-overlay {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  display: flex;
  align-items: center;
  justify-content: center;
  background: rgba(255, 255, 255, 0.9);
  z-index: 15;
  border: 2px dashed var(--primary-color);
  border-radius: 8px;
}

.drag-indicator {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 12px;
  color: var(--primary-color);
}

.drag-indicator svg {
  opacity: 0.8;
}

/**
 * 加载状态
 */
.canvas-loading {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  background: rgba(255, 255, 255, 0.9);
  z-index: 10;
}

.loading-spinner {
  width: 40px;
  height: 40px;
  border: 3px solid #d0c2a8;
  border-top: 3px solid #8b7355;
  border-radius: 50%;
  animation: spin 1s linear infinite;
  margin-bottom: 16px;
}

@keyframes spin {
  0% {
    transform: rotate(0deg);
  }
  100% {
    transform: rotate(360deg);
  }
}

.canvas-loading p {
  color: var(--text-secondary);
  font-size: 14px;
}

/**
 * 空状态
 */
.canvas-empty {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  text-align: center;
  z-index: 5;
}

.empty-icon {
  margin-bottom: 16px;
  opacity: 0.5;
}

.canvas-empty h3 {
  font-size: 18px;
  font-weight: 600;
  color: var(--text-primary);
  margin: 0 0 8px 0;
}

.canvas-empty p {
  font-size: 14px;
  color: var(--text-secondary);
  margin: 0;
  max-width: 300px;
}

/**
 * 属性面板
 */
.properties-panel {
  background: var(--bg-primary);
  border-left: 1px solid var(--border-color);
  display: flex;
  flex-direction: column;
  grid-column: 3;
}

.properties-content {
  padding: 16px;
}

.property-group {
  margin-bottom: 24px;
}

.property-group h4 {
  font-size: 14px;
  font-weight: 600;
  color: var(--text-primary);
  margin: 0 0 12px 0;
}

/**
 * 变换控件
 */
.transform-controls {
  margin-bottom: 16px;
}

.control-buttons {
  display: flex;
  gap: 8px;
  margin-bottom: 12px;
}

.transform-actions {
  display: flex;
  gap: 8px;
  margin-top: 12px;
}

.property-item {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 8px;
  gap: 8px;
}

.property-item:has(.property-range) {
  justify-content: flex-start;
}

.property-item label {
  font-size: 12px;
  color: var(--text-secondary);
  min-width: 60px;
}

.property-input {
  width: 100px;
  padding: 4px 8px;
  border: 1px solid var(--border-color);
  border-radius: 4px;
  background: var(--bg-secondary);
  color: var(--text-primary);
  font-size: 12px;
  text-align: right;
}

.property-input:focus {
  outline: none;
  border-color: var(--primary-color);
}

.property-color {
  width: 100%;
  height: 32px;
  border: 1px solid var(--border-color);
  border-radius: 4px;
  cursor: pointer;
}

.property-range {
  flex: 1;
  margin-right: 10px;
}

.range-value {
  min-width: 40px;
  text-align: right;
  font-size: 12px;
  color: var(--text-secondary);
}

/* 开关样式 */
.switch {
  position: relative;
  display: inline-block;
  width: 50px;
  height: 24px;
}

.switch input {
  opacity: 0;
  width: 0;
  height: 0;
}

.slider {
  position: absolute;
  cursor: pointer;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background-color: #ccc;
  transition: 0.4s;
  border-radius: 24px;
}

.slider:before {
  position: absolute;
  content: '';
  height: 16px;
  width: 16px;
  left: 4px;
  bottom: 4px;
  background-color: white;
  transition: 0.4s;
  border-radius: 50%;
}

input:checked + .slider {
  background-color: var(--primary-color);
}

input:checked + .slider:before {
  transform: translateX(26px);
}

.property-actions {
  margin-top: 24px;
  padding-top: 16px;
  border-top: 1px solid var(--border-color);
}

.btn-danger {
  background: var(--error-color);
  border-color: var(--error-color);
  color: white;
  width: 100%;
}

.btn-danger:hover:not(:disabled) {
  background: var(--error-hover);
  border-color: var(--error-hover);
}

.properties-empty {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  height: 200px;
  text-align: center;
}

.properties-empty .empty-icon {
  margin-bottom: 12px;
  opacity: 0.5;
}

.properties-empty p {
  font-size: 14px;
  color: var(--text-secondary);
  margin: 0;
}

/**
 * 响应式设计
 */
@media (max-width: 1200px) {
  .material-library {
    width: 240px;
  }

  .properties-panel {
    width: 260px;
  }
}

.mobile-tabs {
  display: none;
}

@media (max-width: 768px) {
  .design-workspace {
    display: flex;
    flex-direction: column;
    margin: 0;
    padding: 0;
    padding-bottom: 60px; /* Space for mobile tabs */
  }

  .mobile-tabs {
    display: flex;
    position: fixed;
    bottom: 0;
    left: 0;
    right: 0;
    height: 60px;
    background: var(--bg-card);
    border-top: 1px solid var(--border-light);
    z-index: 999;
    justify-content: space-around;
    align-items: center;
    box-shadow: 0 -2px 10px rgba(0, 0, 0, 0.05);
  }

  .mobile-tab-btn {
    flex: 1;
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: center;
    height: 100%;
    background: none;
    border: none;
    color: var(--text-secondary);
    font-size: 12px;
    gap: 4px;
    padding: 4px 0;
  }

  .mobile-tab-btn.active {
    color: var(--accent-ochre);
    background-color: var(--bg-secondary);
  }

  .mobile-hidden {
    display: none !important;
  }

  .material-library {
    width: 100%;
    height: 100%;
    border-right: none;
    border-bottom: none;
    flex: 1;
  }

  .material-grid {
    grid-template-columns: repeat(auto-fill, minmax(40px, 1fr));
    gap: 4px;
  }

  .material-item {
    padding: 2px;
    border-radius: 4px;
  }

  .material-preview {
    width: 32px;
    height: 32px;
    margin-bottom: 2px;
  }

  .material-name {
    font-size: 8px;
    line-height: 10px;
    white-space: nowrap;
    overflow: hidden;
    text-overflow: ellipsis;
    width: 100%;
    margin-bottom: 0;
  }

  .material-type {
    display: none;
  }

  .category-tab {
    padding: 2px 6px;
    font-size: 9px;
    border-radius: 8px;
  }

  .material-categories {
    gap: 4px;
    margin-bottom: 8px;
  }

  .panel-header {
    padding: 4px 8px;
  }

  .panel-header h3 {
    font-size: 11px;
  }

  .square-sync-btn {
    height: 24px;
    font-size: 10px;
    width: 50px;
  }

  .properties-panel {
    width: 100%;
    height: 100%;
    border-left: none;
    border-top: none;
    flex: 1;
  }

  .canvas-area {
    flex: 1;
    height: 100%;
  }

  .toolbar {
    padding: 0 16px;
    overflow-x: auto;
    white-space: nowrap;
  }

  .toolbar > div {
    flex-shrink: 0;
  }

  .page-title {
    font-size: 18px;
  }

  .design-info {
    margin-left: 8px;
  }

  .design-name-input,
  .design-description-input {
    width: 150px;
    font-size: 12px;
  }

  .ai-assistant-container {
    bottom: 80px;
    right: 16px;
    pointer-events: none; /* 防止容器遮挡点击 */
  }

  .ai-assistant-container > * {
    pointer-events: auto; /* 恢复子元素点击 */
  }
}

/* 针对极小视口优化 (500% 缩放) */
@media (max-width: 480px) {
  .design-workspace {
    padding-bottom: 32px; /* Match new tab height */
  }

  .mobile-tabs {
    height: 32px; /* Extreme shrinking */
    z-index: 9999; /* Ensure topmost visibility */
    pointer-events: auto;
  }

  .mobile-tab-btn {
    font-size: 8px;
    gap: 0; /* 移除间距 */
    padding: 0; /* 移除内边距 */
    transition: all 0.3s ease;
    /* 扩大点击热区，但不影响视觉大小 */
    position: relative;
  }

  .mobile-tab-btn::after {
    content: '';
    position: absolute;
    top: -10px;
    bottom: -10px;
    left: 0;
    right: 0;
  }

  .mobile-tab-btn span {
    transform: scale(0.6); /* 视觉上更小 */
    display: block;
    line-height: 1;
    margin-top: -4px; /* 紧凑排列 */
  }

  .mobile-tab-btn svg {
    width: 14px; /* 最小可视化图标 */
    height: 14px;
    transition: all 0.3s ease;
    margin-top: 2px;
  }

  /* 压缩顶部工具栏 - 用户要求隐藏 */
  .toolbar {
    display: none !important;
  }

  .page-title {
    display: none;
  }

  .design-info,
  .design-name-input,
  .design-description-input {
    display: none; /* 隐藏非必要信息以节省空间 */
  }

  .toolbar-btn {
    padding: 2px 6px;
    font-size: 10px;
    height: 24px;
  }

  .toolbar-select,
  .toolbar-input {
    height: 24px;
    font-size: 10px;
  }

  /* 调整 AI 助手位置 */
  .ai-assistant-container {
    bottom: 40px; /* Just above the 32px tabs */
    right: 4px;
  }

  .ai-float-btn {
    width: 32px;
    height: 32px;
  }

  .ai-float-btn svg {
    width: 16px;
    height: 16px;
  }
}
/**
 * AI Assistant Styles
 */
.ai-assistant-container {
  position: absolute;
  bottom: 24px;
  right: 24px;
  z-index: 100;
  /* Use relative positioning for children */
}

.ai-float-btn {
  width: 48px;
  height: 48px;
  border-radius: 24px;
  background: linear-gradient(135deg, #6366f1, #8b5cf6);
  color: white;
  border: none;
  cursor: pointer;
  box-shadow: 0 4px 12px rgba(99, 102, 241, 0.4);
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all 0.3s ease;
  position: relative; /* Ensure it stays in flow or acts as anchor if needed */
  z-index: 2;
}

.ai-float-btn:hover {
  transform: scale(1.1);
  box-shadow: 0 6px 16px rgba(99, 102, 241, 0.5);
}

.ai-chat-panel {
  position: absolute;
  /* bottom: 60px;  Removed fixed bottom, now handled by dynamic style */
  right: 0;
  width: 320px;
  max-width: calc(100vw - 32px);
  height: 400px;
  background: white;
  border-radius: 12px;
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.15);
  display: flex;
  flex-direction: column;
  overflow: hidden;
  border: 1px solid var(--border-color);
  animation: fadeScale 0.2s ease;
  z-index: 1;
}

@keyframes fadeScale {
  from {
    opacity: 0;
    transform: scale(0.95);
  }
  to {
    opacity: 1;
    transform: scale(1);
  }
}

.ai-chat-header {
  padding: 12px 16px;
  background: linear-gradient(135deg, #6366f1, #8b5cf6);
  color: white;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.ai-chat-header h3 {
  margin: 0;
  font-size: 16px;
  font-weight: 600;
}

.close-btn {
  background: none;
  border: none;
  color: white;
  font-size: 20px;
  cursor: pointer;
  padding: 0;
  line-height: 1;
}

.ai-chat-history {
  flex: 1;
  padding: 16px;
  overflow-y: auto;
  display: flex;
  flex-direction: column;
  gap: 12px;
  background: #f9fafb;
}

.chat-message {
  max-width: 85%;
  padding: 8px 12px;
  border-radius: 12px;
  font-size: 14px;
  line-height: 1.4;
}

.chat-message.user {
  align-self: flex-end;
  background: #6366f1;
  color: white;
  border-bottom-right-radius: 4px;
}

.chat-message.ai {
  align-self: flex-start;
  background: white;
  border: 1px solid #e5e7eb;
  color: #374151;
  border-bottom-left-radius: 4px;
}

.ai-chat-input {
  padding: 12px;
  border-top: 1px solid #e5e7eb;
  background: white;
  display: flex;
  gap: 8px;
}

.ai-chat-input input {
  flex: 1;
  padding: 8px 12px;
  border: 1px solid #e5e7eb;
  border-radius: 20px;
  font-size: 14px;
  outline: none;
}

.ai-chat-input input:focus {
  border-color: #6366f1;
}

.ai-chat-input button {
  padding: 8px 16px;
  background: #6366f1;
  color: white;
  border: none;
  border-radius: 20px;
  cursor: pointer;
  font-size: 14px;
  transition: background 0.2s;
}

.ai-chat-input button:disabled {
  background: #c7c9d9;
  cursor: not-allowed;
}

.typing-indicator span {
  display: inline-block;
  width: 6px;
  height: 6px;
  background: #9ca3af;
  border-radius: 50%;
  margin: 0 2px;
  animation: bounce 1.4s infinite both;
}

.typing-indicator span:nth-child(1) {
  animation-delay: -0.32s;
}
.typing-indicator span:nth-child(2) {
  animation-delay: -0.16s;
}

@keyframes bounce {
  0%,
  80%,
  100% {
    transform: scale(0);
  }
  40% {
    transform: scale(1);
  }
}

/* 设计记录面板样式 */
.record-overlay {
  position: fixed;
  inset: 0;
  background: rgba(0, 0, 0, 0.35);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 50;
}
.record-panel {
  width: 800px;
  max-width: calc(100vw - 48px);
  max-height: calc(100vh - 48px);
  background: var(--bg-card);
  border: 1px solid var(--border-light);
  border-radius: var(--radius-xl);
  box-shadow: var(--shadow-lg);
  overflow: auto;
}
.record-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 12px 16px;
  border-bottom: 1px solid var(--border-light);
}
.record-list {
  padding: 16px;
}
.record-footer {
  display: flex;
  justify-content: flex-end;
  padding: 12px 16px;
  border-top: 1px solid var(--border-light);
}

/* Voice Control Styles */
.mic-btn {
  background: none !important;
  color: #6366f1 !important;
  border: 1px solid #e5e7eb !important;
  padding: 8px !important;
  width: 36px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.mic-btn:hover {
  background: #f3f4f6 !important;
}

.mic-btn.listening {
  color: #ef4444 !important;
  border-color: #ef4444 !important;
  background: #fef2f2 !important;
  animation: pulse 1.5s infinite;
}

.mic-btn.hands-free {
  color: #10b981 !important;
  border-color: #10b981 !important;
  background: #ecfdf5 !important;
}

.mic-btn.hands-free.listening {
  color: #ef4444 !important;
  border-color: #ef4444 !important;
  background: #fef2f2 !important;
}

@keyframes pulse {
  0% {
    box-shadow: 0 0 0 0 rgba(239, 68, 68, 0.4);
  }
  70% {
    box-shadow: 0 0 0 6px rgba(239, 68, 68, 0);
  }
  100% {
    box-shadow: 0 0 0 0 rgba(239, 68, 68, 0);
  }
}

.icon-btn {
  background: rgba(255, 255, 255, 0.2);
  border: none;
  color: white;
  width: 24px;
  height: 24px;
  border-radius: 4px;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  font-size: 14px;
  padding: 0;
}

.icon-btn:hover {
  background: rgba(255, 255, 255, 0.3);
}

.icon-btn.active {
  background: rgba(255, 255, 255, 0.4);
}

.icon-btn.danger {
  background: rgba(239, 68, 68, 0.6);
}

.icon-btn.danger:hover {
  background: rgba(239, 68, 68, 0.8);
}

.vase-controls-panel {
  padding: 12px;
  background: var(--bg-secondary);
  border-bottom: 1px solid var(--border-color);
  display: flex;
  gap: 16px;
  justify-content: center;
  flex-shrink: 0;
}

.vase-toggle {
  display: flex;
  align-items: center;
}

.vase-toggle label {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 13px;
  color: var(--text-primary);
  cursor: pointer;
  user-select: none;
}

.vase-toggle input[type='checkbox'] {
  accent-color: var(--primary-color);
  width: 16px;
  height: 16px;
  cursor: pointer;
}

.toolbar-btn {
  height: 32px;
  padding: 0 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #fff;
  border: 1px solid #ccc;
  border-radius: 4px;
  cursor: pointer;
  font-size: 13px;
  color: #5d5642;
  transition: all 0.2s;
  white-space: nowrap;
}

.toolbar-btn:hover:not(:disabled) {
  background: #f5f5f5;
  border-color: #bbb;
}

.toolbar-btn:disabled {
  opacity: 0.6;
  cursor: not-allowed;
  background: #f0f0f0;
}

.toolbar-btn.primary {
  background: #fff;
  border-color: #ccc;
  color: #333;
  font-weight: 600;
}

.toolbar-btn.primary:hover:not(:disabled) {
  background: #f5f5f5;
  border-color: #bbb;
}

.toolbar-input {
  height: 32px;
  padding: 0 8px;
  border: 1px solid #ccc;
  border-radius: 4px;
  font-size: 13px;
  color: #333;
  outline: none;
  transition: border-color 0.2s;
  width: 160px;
}

.toolbar-input:focus {
  border-color: #8b7355;
}
</style>
