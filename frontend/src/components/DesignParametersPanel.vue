<template>
  <div class="design-parameters-panel">
    <!-- Tablet Dimensions -->
    <div class="param-section">
      <div class="section-header">
        <span class="icon">🪦</span>
        <span class="title">{{ t('design.params.tablet') }}</span>
      </div>
      <div class="param-grid">
        <div class="param-item">
          <label>{{ t('design.params.width') }}</label>
          <div class="input-wrapper">
            <input
              type="number"
              v-model.number="store.config.width"
              step="0.1"
              min="0.3"
              max="2.0"
            />
            <span class="unit">m</span>
          </div>
        </div>
        <div class="param-item">
          <label>{{ t('design.params.height') }}</label>
          <div class="input-wrapper">
            <input
              type="number"
              v-model.number="store.config.height"
              step="0.1"
              min="0.4"
              max="3.0"
            />
            <span class="unit">m</span>
          </div>
        </div>
      </div>
    </div>

    <!-- Vase Options -->
    <div class="param-section">
      <div class="section-header">
        <span class="icon">🏺</span>
        <span class="title">{{ t('design.params.vase') }}</span>
      </div>
      <div class="param-grid">
        <div class="param-item full-width">
           <div style="display: flex; gap: 16px;">
             <label class="checkbox-label">
               <input type="checkbox" :checked="store.config.vaseLeftVisible" @change="store.update({ vaseLeftVisible: ($event.target as HTMLInputElement).checked })">
               {{ t('design.params.left') }}
             </label>
             <label class="checkbox-label">
               <input type="checkbox" :checked="store.config.vaseRightVisible" @change="store.update({ vaseRightVisible: ($event.target as HTMLInputElement).checked })">
               {{ t('design.params.right') }}
             </label>
           </div>
        </div>

        <div class="param-item full-width" v-if="store.config.vaseLeftVisible || store.config.vaseRightVisible">
           <label class="checkbox-label">
             <input type="checkbox" :checked="store.config.vaseMatchesTexture" @change="store.update({ vaseMatchesTexture: ($event.target as HTMLInputElement).checked })">
             {{ t('design.params.matchTexture') }}
           </label>
        </div>

        <div v-if="store.config.vaseModelUrl" class="param-item full-width" style="margin-top: 8px; border-top: 1px dashed #eee; padding-top: 8px;">
             <div style="display: flex; justify-content: space-between; align-items: center;">
               <span style="font-size: 12px; color: #666;">{{ t('design.params.customModel') }}</span>
               <button class="clear-btn" @click="removeVase">{{ t('design.params.removeModel') }}</button>
             </div>
        </div>
      </div>
    </div>

    <!-- Text Options -->
    <div class="param-section" :class="{ disabled: !selectedText && store.config.texts.length > 0 }">
      <div class="section-header">
        <span class="icon">📝</span>
        <span class="title">{{ t('design.params.text') }}</span>
        <div style="display:flex; gap:4px; margin-left:auto;">
          <button class="action-btn" @click="addNewText" :title="t('design.params.addText')">
            +
          </button>
          <button
            v-if="selectedText"
            class="action-btn delete"
            @click="removeSelectedText"
            :title="t('design.params.removeText')"
          >
            -
          </button>
        </div>
      </div>
      <div v-if="selectedText" class="param-grid">
        <div class="param-item full-width">
          <label>{{ t('design.params.content') }}</label>
          <textarea
            :value="selectedText.content"
            @input="updateTextField('content', ($event.target as HTMLTextAreaElement).value)"
            rows="2"
            :placeholder="t('design.params.inputPlaceholder')"
            class="text-area"
          ></textarea>
        </div>
        <div class="param-item full-width">
          <label>{{ t('design.params.style') }}</label>
          <div class="style-toolbar">
            <button
              class="tool-btn"
              :class="{ active: selectedText.fontWeight === 'bold' }"
              @click="updateTextField('fontWeight', selectedText.fontWeight === 'bold' ? 'normal' : 'bold')"
              title="Bold"
            >B</button>
            <button
              class="tool-btn"
              :class="{ active: selectedText.fontStyle === 'italic' }"
              @click="updateTextField('fontStyle', selectedText.fontStyle === 'italic' ? 'normal' : 'italic')"
              title="Italic"
            >I</button>
            <button
              class="tool-btn"
              :class="{ active: selectedText.underline }"
              @click="updateTextField('underline', !selectedText.underline)"
              title="Underline"
            >U</button>
            <div class="divider"></div>
            <button
              class="tool-btn"
              :class="{ active: selectedText.isVertical }"
              @click="updateTextField('isVertical', !selectedText.isVertical)"
              title="Vertical Text"
            >
              <span style="writing-mode: vertical-lr; font-size: 10px; line-height: 1;">竖</span>
            </button>
          </div>
        </div>

        <div class="param-item">
          <label>{{ t('design.params.font') }}</label>
          <select
            :value="selectedText.fontFamily"
            @change="updateTextField('fontFamily', ($event.target as HTMLSelectElement).value)"
            class="select-input"
          >
            <option value="serif">{{ t('design.params.fonts.serif') }}</option>
            <option value="sans-serif">{{ t('design.params.fonts.sans') }}</option>
            <option value="楷体">{{ t('design.params.fonts.kaiti') }}</option>
            <option value="monospace">{{ t('design.params.fonts.mono') }}</option>
            <option value="cursive">{{ t('design.params.fonts.cursive') }}</option>
          </select>
        </div>
        <div class="param-item">
          <label>{{ t('design.params.size') }}</label>
          <div class="input-wrapper">
            <input
              type="number"
              :value="selectedText.fontSize"
              @input="updateTextField('fontSize', +($event.target as HTMLInputElement).value)"
              min="4"
              max="200"
              step="1"
            />
            <span class="unit">px</span>
          </div>
        </div>

        <!-- Physical Size Estimation (Rough) -->
        <div class="param-item">
          <label>{{ t('design.params.inch') }}</label>
          <div class="input-wrapper">
            <input
              type="number"
              :value="Number((selectedText.fontSize / 10).toFixed(1))"
              @input="updateTextField('fontSize', +($event.target as HTMLInputElement).value * 10)"
              step="0.1"
              min="0.5"
            />
            <span class="unit">"</span>
          </div>
        </div>

        <div class="param-item">
           <label>{{ t('design.params.color') }}</label>
           <div class="color-picker-wrapper">
             <input
               type="color"
               :value="selectedText.color"
               @input="updateTextField('color', ($event.target as HTMLInputElement).value)"
               class="color-input"
             />
             <div class="color-swatches">
               <button class="swatch black" @click="updateTextField('color', '#000000')" title="Black"></button>
               <button class="swatch white" @click="updateTextField('color', '#ffffff')" title="White"></button>
               <button class="swatch gold" @click="updateTextField('color', '#d4af37')" title="Gold"></button>
             </div>
           </div>
        </div>


            <div class="param-item full-width">
               <label>{{ t('design.params.opacity') }}</label>
           <input
             type="range"
             :value="selectedText.opacity"
             @input="updateTextField('opacity', +($event.target as HTMLInputElement).value)"
             min="0"
             max="1"
             step="0.1"
             class="range-input"
           />
        </div>
        <div class="param-item">
          <label>{{ t('design.params.rotation') }}</label>
          <div class="input-wrapper">
            <input
              type="number"
              :value="selectedText.rotation"
              @input="updateTextField('rotation', +($event.target as HTMLInputElement).value)"
              step="1"
              min="-180"
              max="180"
            />
            <span class="unit">°</span>
          </div>
        </div>
        <div class="param-item">
          <label>{{ t('design.params.positionX') }}</label>
          <div class="input-wrapper">
            <input
              type="number"
              :value="selectedText.x"
              @input="updateTextField('x', +($event.target as HTMLInputElement).value)"
              step="0.01"
            />
            <span class="unit">m</span>
          </div>
        </div>
        <div class="param-item">
          <label>{{ t('design.params.positionY') }}</label>
          <div class="input-wrapper">
            <input
              type="number"
              :value="selectedText.y"
              @input="updateTextField('y', +($event.target as HTMLInputElement).value)"
              step="0.01"
            />
            <span class="unit">m</span>
          </div>
        </div>
         <div class="param-item">
          <label>{{ t('design.params.align') }}</label>
          <select
            :value="selectedText.align"
            @change="updateTextField('align', ($event.target as HTMLSelectElement).value)"
            class="select-input"
          >
            <option value="center">{{ t('design.params.aligns.center') }}</option>
            <option value="left">{{ t('design.params.aligns.left') }}</option>
            <option value="right">{{ t('design.params.aligns.right') }}</option>
          </select>
        </div>

        <!-- Advanced Text Options -->
        <div class="param-item">
          <label>{{ t('design.params.spacing') }}</label>
          <div class="input-wrapper">
             <input
               type="number"
               :value="selectedText.letterSpacing || 0"
               @input="updateTextField('letterSpacing', +($event.target as HTMLInputElement).value)"
               step="1"
               min="-10"
               max="50"
             />
             <span class="unit">px</span>
          </div>
        </div>

        <div class="param-item">
          <label>{{ t('design.params.lineHeight') }}</label>
          <div class="input-wrapper">
             <input
               type="number"
               :value="selectedText.lineHeight || 1.2"
               @input="updateTextField('lineHeight', +($event.target as HTMLInputElement).value)"
               step="0.1"
               min="0.8"
               max="3.0"
             />
          </div>
        </div>

        <div class="param-item full-width">
           <label>{{ t('design.params.curve') }}</label>
           <div style="display:flex; align-items:center; gap:8px;">
             <input
               type="range"
               :value="selectedText.curveStrength || 0"
               @input="updateTextField('curveStrength', +($event.target as HTMLInputElement).value)"
               min="-100"
               max="100"
               step="1"
               class="range-input"
             />
             <span style="width: 32px; text-align:right; font-size:12px;">{{ selectedText.curveStrength || 0 }}</span>
           </div>
        </div>


        <div class="param-item full-width">
          <label>{{ t('design.params.effect') }}</label>
          <select
            :value="selectedText.effect || 'none'"
            @change="updateTextField('effect', ($event.target as HTMLSelectElement).value)"
            class="select-input"
          >
            <option value="none">{{ t('design.params.effects.none') }}</option>
            <option value="sunk">{{ t('design.params.effects.sunk') }}</option>
            <option value="raised">{{ t('design.params.effects.raised') }}</option>
            <option value="outline">{{ t('design.params.effects.outline') }}</option>
            <option value="shadow">{{ t('design.params.effects.shadow') }}</option>
          </select>
        </div>
      </div>
      <div v-else class="empty-msg">
        {{ store.config.texts.length > 0 ? t('design.params.emptyText') : t('design.params.noText') }}
      </div>
    </div>

    <!-- Ceramic Photo Controls -->
    <div class="param-section" :class="{ disabled: !selectedCeramic }">
      <div class="section-header">
        <span class="icon">🖼️</span>
        <span class="title">{{ t('design.params.ceramic') }}</span>
        <button
          v-if="selectedCeramic"
          class="clear-btn"
          @click="removeSelectedCeramic"
        >
          {{ t('design.params.removeCeramic') }}
        </button>
      </div>

      <div v-if="selectedCeramic" class="param-grid">
        <div class="param-item full-width">
          <label>{{ t('design.params.shape') }}</label>
          <div class="shape-selector">
            <button
              class="shape-btn"
              :class="{ active: selectedCeramic.shape === 'oval' }"
              @click="updateCeramicField('shape', 'oval')"
            >
              {{ t('design.params.oval') }}
            </button>
            <button
              class="shape-btn"
              :class="{ active: selectedCeramic.shape === 'rect' }"
              @click="updateCeramicField('shape', 'rect')"
            >
              {{ t('design.params.rect') }}
            </button>
          </div>
        </div>

        <div class="param-item">
          <label>{{ t('design.params.width') }}</label>
          <div class="input-wrapper">
            <input
              type="number"
              :value="Number(selectedCeramic.width).toFixed(3)"
              @input="updateCeramicField('width', +($event.target as HTMLInputElement).value)"
              step="0.01"
              min="0.01"
            />
            <span class="unit">m</span>
          </div>
        </div>
        <div class="param-item">
          <label>{{ t('design.params.height') }}</label>
          <div class="input-wrapper">
            <input
              type="number"
              :value="Number(selectedCeramic.height).toFixed(3)"
              @input="updateCeramicField('height', +($event.target as HTMLInputElement).value)"
              step="0.01"
              min="0.01"
            />
            <span class="unit">m</span>
          </div>
        </div>

        <div class="param-item">
          <label>{{ t('design.params.positionX') }}</label>
          <div class="input-wrapper">
            <input
              type="number"
              :value="selectedCeramic.x"
              @input="updateCeramicField('x', +($event.target as HTMLInputElement).value)"
              step="0.01"
            />
            <span class="unit">m</span>
          </div>
        </div>
        <div class="param-item">
          <label>{{ t('design.params.positionY') }}</label>
          <div class="input-wrapper">
            <input
              type="number"
              :value="selectedCeramic.y"
              @input="updateCeramicField('y', +($event.target as HTMLInputElement).value)"
              step="0.01"
            />
            <span class="unit">m</span>
          </div>
        </div>

        <div class="param-item">
           <label>{{ t('design.params.borderWidth') }}</label>
           <div class="input-wrapper">
             <input
               type="number"
               :value="selectedCeramic.borderWidth || 0"
               @input="updateCeramicField('borderWidth', +($event.target as HTMLInputElement).value)"
               step="0.001"
               min="0"
               max="0.1"
             />
             <span class="unit">m</span>
           </div>
        </div>

        <div class="param-item">
           <label>{{ t('design.params.borderColor') }}</label>
           <input
             type="color"
             :value="selectedCeramic.borderColor || '#ffffff'"
             @input="updateCeramicField('borderColor', ($event.target as HTMLInputElement).value)"
             class="color-input"
           />
        </div>

        <div class="param-item full-width">
               <label>{{ t('design.params.blendMode') }}</label>
               <select
                 :value="selectedCeramic.blendMode || 'normal'"
                 @change="updateCeramicField('blendMode', ($event.target as HTMLSelectElement).value)"
                 class="select-input"
               >
                 <option value="normal">{{ t('design.params.blends.normal') }}</option>
                 <option value="multiply">{{ t('design.params.blends.multiply') }}</option>
                 <option value="overlay">{{ t('design.params.blends.overlay') }}</option>
                 <option value="screen">{{ t('design.params.blends.screen') }}</option>
               </select>
        </div>

        <div class="param-item full-width">
           <label>{{ t('design.params.opacity') }}</label>
           <input
             type="range"
             :value="selectedCeramic.opacity"
             @input="updateCeramicField('opacity', +($event.target as HTMLInputElement).value)"
             min="0"
             max="1"
             step="0.1"
             class="range-input"
           />
        </div>
      </div>
      <div v-else class="empty-msg">
        {{ t('design.params.emptyCeramic') }}
      </div>
    </div>

    <!-- Overlay/Art Controls -->
    <div class="param-section" :class="{ disabled: !selectedOverlay }">
      <div class="section-header">
        <span class="icon">🖼️</span>
        <span class="title">{{ t('design.params.artOptions') }}</span>
        <button
          v-if="selectedOverlay"
          class="clear-btn"
          @click="removeSelectedOverlay"
        >
          {{ t('design.params.removeOverlay') }}
        </button>
      </div>

      <div v-if="selectedOverlay" class="param-grid">
        <div class="param-item">
          <label>{{ t('design.params.scaleX') }}</label>
          <div class="input-wrapper">
            <input
              type="number"
              :value="selectedOverlay.scaleX"
              @input="updateOverlayField('scaleX', +($event.target as HTMLInputElement).value)"
              step="0.1"
              min="0.1"
              max="5.0"
            />
          </div>
        </div>
        <div class="param-item">
          <label>{{ t('design.params.scaleY') }}</label>
          <div class="input-wrapper">
            <input
              type="number"
              :value="selectedOverlay.scaleY"
              @input="updateOverlayField('scaleY', +($event.target as HTMLInputElement).value)"
              step="0.1"
              min="0.1"
              max="5.0"
            />
          </div>
        </div>
        <div class="param-item">
          <label>{{ t('design.params.rotation') }}</label>
          <div class="input-wrapper">
            <input
              type="number"
              :value="selectedOverlay.rotation"
              @input="updateOverlayField('rotation', +($event.target as HTMLInputElement).value)"
              step="1"
              min="-180"
              max="180"
            />
            <span class="unit">°</span>
          </div>
        </div>
        <div class="param-item">
          <label>{{ t('design.params.positionX') }}</label>
          <div class="input-wrapper">
            <input
              type="number"
              :value="selectedOverlay.x"
              @input="updateOverlayField('x', +($event.target as HTMLInputElement).value)"
              step="0.01"
            />
            <span class="unit">m</span>
          </div>
        </div>
        <div class="param-item">
          <label>{{ t('design.params.positionY') }}</label>
          <div class="input-wrapper">
            <input
              type="number"
              :value="selectedOverlay.y"
              @input="updateOverlayField('y', +($event.target as HTMLInputElement).value)"
              step="0.01"
            />
            <span class="unit">m</span>
          </div>
        </div>
        <div class="param-item full-width">
           <label>{{ t('design.params.opacity') }}</label>
           <input
             type="range"
             :value="selectedOverlay.opacity"
             @input="updateOverlayField('opacity', +($event.target as HTMLInputElement).value)"
             min="0"
             max="1"
             step="0.1"
             class="range-input"
           />
        </div>

        <div class="param-item full-width">
           <label>{{ t('design.params.color') }}</label>
           <div class="color-picker-wrapper">
             <input
               type="color"
               :value="selectedOverlay.color || '#ffffff'"
               @input="updateOverlayField('color', ($event.target as HTMLInputElement).value)"
               class="color-input"
             />
             <div class="color-swatches">
               <button class="swatch" style="background:transparent; border:1px solid #ccc" @click="updateOverlayField('color', '')" :title="t('design.params.colors.none')"></button>
               <button class="swatch black" @click="updateOverlayField('color', '#000000')" :title="t('design.params.colors.black')"></button>
               <button class="swatch white" @click="updateOverlayField('color', '#ffffff')" :title="t('design.params.colors.white')"></button>
               <button class="swatch gold" @click="updateOverlayField('color', '#d4af37')" :title="t('design.params.colors.gold')"></button>
             </div>
           </div>
        </div>


        <div class="param-item full-width">
          <label>{{ t('design.params.effect') }}</label>
          <select
            :value="selectedOverlay.effect || 'none'"
            @change="updateOverlayField('effect', ($event.target as HTMLSelectElement).value)"
            class="select-input"
          >
            <option value="none">{{ t('design.params.effects.none') }}</option>
            <option value="sunk">{{ t('design.params.effects.sunk') }}</option>
            <option value="raised">{{ t('design.params.effects.raised') }}</option>
            <option value="outline">{{ t('design.params.effects.outline') }}</option>
            <option value="shadow">{{ t('design.params.effects.shadow') }}</option>
          </select>
        </div>

        <div class="param-item full-width">
           <label>{{ t('design.params.tools') }}</label>
           <div style="display:flex; flex-direction:column; gap:8px;">
             <div style="display:flex; gap:8px;">
               <button
                 class="text-btn"
                 :class="{ active: store.isEraserActive }"
                 @click="store.toggleEraser()"
                 :title="t('design.params.toolsToggle')"
                 style="flex:1;"
               >
                 {{ store.isEraserActive ? t('design.params.stopTools') : t('design.params.startTools') }}
               </button>
               <button
                 v-if="selectedOverlay.erasures && selectedOverlay.erasures.length > 0"
                 class="action-btn"
                 @click="store.clearErasures(selectedOverlay.id)"
                 :title="t('design.params.resetAll')"
                 style="width: 32px;"
               >
                 ↺
               </button>
             </div>

             <div v-if="store.isEraserActive" class="shape-selector">
                <button
                  class="shape-btn"
                  :class="{ active: store.eraserMode === 'erase' }"
                  @click="store.setEraserMode('erase')"
                  :title="t('design.params.eraseTitle')"
                >
                  {{ t('design.params.erase') }}
                </button>
                <button
                  class="shape-btn"
                  :class="{ active: store.eraserMode === 'restore' }"
                  @click="store.setEraserMode('restore')"
                  :title="t('design.params.restoreTitle')"
                >
                  {{ t('design.params.restore') }}
                </button>
             </div>
           </div>
           <p v-if="store.isEraserActive" style="font-size:11px; color:#666; margin-top:4px;">
             {{ store.eraserMode === 'erase' ? t('design.params.eraseDesc') : t('design.params.restoreDesc') }}
           </p>
        </div>
      </div>
      <div v-else class="empty-msg">
        {{ t('design.params.selectOverlayHint') }}
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import { useI18n } from 'vue-i18n'
import { useTombstoneStore } from '@/stores/tombstone'
import type { OverlayConfig, TextConfig, CeramicPhotoConfig } from '@/stores/tombstone'

const store = useTombstoneStore()
const { t } = useI18n()

const selectedOverlay = computed(() =>
  store.config.overlays.find(o => o.id === store.selectedOverlayId)
)

const selectedText = computed(() =>
  store.config.texts.find(t => t.id === store.selectedTextId)
)

const selectedCeramic = computed(() =>
  store.config.ceramicPhotos.find(c => c.id === store.selectedCeramicId)
)

const updateCeramicField = (key: keyof CeramicPhotoConfig, value: any) => {
  if (store.selectedCeramicId) {
    store.updateCeramicPhoto(store.selectedCeramicId, { [key]: value })
  }
}

const removeSelectedCeramic = () => {
  if (store.selectedCeramicId) {
    if (confirm(t('design.params.confirmRemoveCeramic'))) {
      store.removeCeramicPhoto(store.selectedCeramicId)
    }
  }
}

const updateOverlayField = (field: keyof OverlayConfig, value: any) => {
  if (store.selectedOverlayId) {
    store.updateOverlay(store.selectedOverlayId, { [field]: value })
  }
}

const removeSelectedOverlay = () => {
  if (store.selectedOverlayId) {
    store.removeOverlay(store.selectedOverlayId)
  }
}

const removeVase = () => {
  store.update({ vaseModelUrl: undefined, vaseImageUrl: undefined })
}

const updateTextField = (field: keyof TextConfig, value: any) => {
  if (store.selectedTextId) {
    store.updateText(store.selectedTextId, { [field]: value })
  }
}

const addNewText = () => {
  const newText: TextConfig = {
    id: 'text-' + Date.now(),
    content: t('design.params.defaultText'),
    fontFamily: 'serif',
    fontSize: 6,
    color: '#2c2c2c',
    opacity: 1,
    align: 'center',
    lineHeight: 1.2,
    fontWeight: 'bold',
    fontStyle: 'normal',
    underline: false,
    x: 0,
    y: 0,
    rotation: 0
  }
  store.addText(newText)
}

const removeSelectedText = () => {
  if (store.selectedTextId) {
    store.removeText(store.selectedTextId)
  }
}
</script>

<style scoped>
.design-parameters-panel {
  background: #f0efe9; /* Beige background like reference */
  border-left: 1px solid #dcdbd5;
  padding: 12px;
  display: flex;
  flex-direction: column;
  gap: 24px;
  font-family: 'Segoe UI', sans-serif;
  overflow-y: auto;
  height: 100%;
  width: 100%;
}

.param-section {
  display: flex;
  flex-direction: column;
  gap: 12px;
  width: 100%;
}

.section-header {
  display: flex;
  align-items: center;
  gap: 8px;
  font-weight: 600;
  color: #5d5642;
  margin-bottom: 4px;
  font-size: 14px;
  padding-bottom: 8px;
  border-bottom: 1px solid rgba(0,0,0,0.05);
}

.title {
  text-transform: uppercase;
  letter-spacing: 0.5px;
}

.param-grid {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.param-item {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.param-item.full-width {
  width: 100%;
}

.param-item label {
  font-size: 12px;
  color: #666;
  font-weight: 500;
}

.input-wrapper {
  position: relative;
  display: flex;
  align-items: center;
}

input[type="number"] {
  width: 100%;
  background: white;
  border: 1px solid #ccc;
  border-radius: 4px;
  padding: 6px 8px;
  font-size: 13px;
  color: #333;
  transition: border-color 0.2s;
}

input[type="number"]:focus {
  outline: none;
  border-color: #8b7355;
}

.unit {
  position: absolute;
  right: 8px;
  font-size: 11px;
  color: #999;
  pointer-events: none;
}

.range-input {
  width: 100%;
  accent-color: #8b7355;
  height: 4px;
  margin: 10px 0;
}

.text-area {
  width: 100%;
  min-height: 60px;
  border: 1px solid #ccc;
  border-radius: 4px;
  padding: 6px 8px;
  font-size: 12px;
  font-family: inherit;
  resize: vertical;
}

.text-area:focus {
  outline: none;
  border-color: #8b7355;
}

.select-input {
  width: 100%;
  background: white;
  border: 1px solid #ccc;
  border-radius: 4px;
  padding: 6px 8px;
  font-size: 12px;
  color: #333;
  height: 32px;
}

.color-picker-wrapper {
  display: flex;
  align-items: center;
  gap: 8px;
  background: white;
  padding: 4px;
  border: 1px solid #ccc;
  border-radius: 4px;
}

.color-input {
  width: 24px;
  height: 24px;
  padding: 0;
  border: none;
  background: none;
  cursor: pointer;
}

.color-swatches {
  display: flex;
  gap: 4px;
  margin-left: auto;
}

.swatch {
  width: 18px;
  height: 18px;
  border-radius: 2px;
  border: 1px solid #ddd;
  cursor: pointer;
  padding: 0;
}

.swatch.black { background: #000; }
.swatch.white { background: #fff; }
.swatch.gold { background: #d4af37; }

.clear-btn {
  margin-left: auto;
  font-size: 11px;
  color: #d9534f;
  background: none;
  border: none;
  cursor: pointer;
  text-decoration: underline;
}

.action-btn {
  width: 24px;
  height: 24px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #fff;
  border: 1px solid #ccc;
  border-radius: 4px;
  cursor: pointer;
  font-size: 14px;
  color: #5d5642;
  transition: all 0.2s;
}

.action-btn:hover {
  background: #f5f5f5;
  border-color: #bbb;
}

.action-btn.delete {
  color: #d9534f;
  border-color: #d9534f;
  background: #fff0f0;
}

.text-btn {
  width: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #fff;
  border: 1px solid #ccc;
  border-radius: 4px;
  cursor: pointer;
  font-size: 12px;
  color: #5d5642;
  transition: all 0.2s;
  padding: 6px;
}

.text-btn:hover {
  background: #f5f5f5;
  border-color: #bbb;
}

.text-btn.active {
  background: #f0efe9;
  border-color: #dcdbd5;
  color: #333;
  font-weight: 600;
}

.empty-msg {
  font-size: 13px;
  color: #999;
  font-style: italic;
  padding: 20px 0;
  text-align: center;
  background: rgba(0,0,0,0.02);
  border-radius: 4px;
}

.disabled {
  opacity: 0.5;
  pointer-events: none;
}

/* Scrollbar styling */
.design-parameters-panel::-webkit-scrollbar {
  width: 6px;
}
.design-parameters-panel::-webkit-scrollbar-thumb {
  background: #ccc;
  border-radius: 3px;
}

.shape-selector {
  display: flex;
  gap: 8px;
  background: white;
  padding: 4px;
  border: 1px solid #ccc;
  border-radius: 4px;
}

.shape-btn {
  flex: 1;
  padding: 4px;
  font-size: 11px;
  border: 1px solid transparent;
  background: none;
  border-radius: 3px;
  cursor: pointer;
  color: #666;
  transition: all 0.2s;
}

.shape-btn.active {
  background: #f0efe9;
  border-color: #dcdbd5;
  color: #333;
  font-weight: 600;
}

.shape-btn:hover:not(.active) {
    background: #f8f8f8;
  }

  @media (max-width: 768px) {
    .design-parameters-panel {
      padding: 4px;
      gap: 6px;
    }
    .section-header {
      font-size: 10px;
      padding-bottom: 2px;
      margin-bottom: 2px;
      gap: 4px;
    }
    .title {
      font-size: 10px;
      letter-spacing: 0;
    }
    .icon {
      font-size: 12px;
    }
    .param-grid {
      gap: 4px;
    }
    .param-item {
      gap: 0;
    }
    .param-item label {
      font-size: 8px;
      margin-bottom: 1px;
    }
    input[type="number"],
    .select-input,
    .color-picker-wrapper,
    .text-area {
      padding: 0 2px;
      font-size: 9px;
      min-height: 18px;
      height: 18px;
      border-radius: 2px;
    }
    .text-area {
      height: auto;
      min-height: 24px;
      padding: 2px;
    }
    .action-btn {
      width: 16px;
      height: 16px;
      font-size: 10px;
      border-radius: 2px;
    }
    .unit {
      font-size: 8px;
      right: 2px;
    }
    .swatch {
      width: 10px;
      height: 10px;
    }
    .tool-btn, .text-btn {
      padding: 2px;
      font-size: 9px;
    }
    .shape-selector {
        gap: 4px;
        padding: 2px;
    }
    .shape-btn {
        font-size: 9px;
        padding: 2px;
    }
    .clear-btn {
        font-size: 9px;
    }
    .checkbox-label {
        font-size: 9px;
    }
    input[type="checkbox"] {
        transform: scale(0.7);
    }
  }
</style>
