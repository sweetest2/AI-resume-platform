<template>
  <div class="md-body" v-html="html"></div>
</template>

<script setup>
import { computed } from 'vue'
import { marked } from 'marked'
import DOMPurify from 'dompurify'

const props = defineProps({ content: { type: String, default: '' } })

const html = computed(() => {
  if (!props.content) return ''
  return DOMPurify.sanitize(marked.parse(props.content))
})
</script>

<style scoped>
.md-body {
  font-size: 14px;
  line-height: 1.8;
  color: #303133;
  word-break: break-word;
}
.md-body :deep(h1),
.md-body :deep(h2),
.md-body :deep(h3) {
  margin: 16px 0 8px;
  font-weight: 600;
  color: #1a1a2e;
}
.md-body :deep(h1) { font-size: 20px; }
.md-body :deep(h2) { font-size: 17px; border-bottom: 1px solid #ebeef5; padding-bottom: 6px; }
.md-body :deep(h3) { font-size: 15px; }
.md-body :deep(p) { margin: 8px 0; }
.md-body :deep(ul), .md-body :deep(ol) { padding-left: 20px; margin: 8px 0; }
.md-body :deep(li) { margin: 4px 0; }
.md-body :deep(code) {
  background: #f0f2f5;
  padding: 2px 6px;
  border-radius: 3px;
  font-size: 13px;
  color: #c7254e;
}
.md-body :deep(pre) {
  background: #1e1e2e;
  color: #cdd6f4;
  padding: 14px 16px;
  border-radius: 6px;
  overflow-x: auto;
  margin: 10px 0;
}
.md-body :deep(pre code) {
  background: none;
  color: inherit;
  padding: 0;
}
.md-body :deep(blockquote) {
  border-left: 4px solid #409eff;
  margin: 10px 0;
  padding: 8px 16px;
  background: #ecf5ff;
  border-radius: 0 4px 4px 0;
  color: #409eff;
}
.md-body :deep(table) {
  width: 100%;
  border-collapse: collapse;
  margin: 10px 0;
}
.md-body :deep(th), .md-body :deep(td) {
  border: 1px solid #ebeef5;
  padding: 8px 12px;
  text-align: left;
}
.md-body :deep(th) {
  background: #f5f7fa;
  font-weight: 600;
}
.md-body :deep(strong) { color: #1a1a2e; }
.md-body :deep(hr) {
  border: none;
  border-top: 1px solid #ebeef5;
  margin: 16px 0;
}
</style>
