<template>
       <div style="display: flex; gap: 20px">
                  <!-- 左侧图片 -->
                  <el-skeleton-item
                    variant="image"
                    style="width: 200px; height: 150px; flex-shrink: 0"
                  />

                  <!-- 右侧内容 -->
                  <div style="flex: 1">
                    <!-- 标题 -->
                    <el-skeleton-item
                      variant="h3"
                      style="width: 70%; margin-bottom: 15px"
                    />

                    <!-- 描述文本 -->
                    <div style="margin-bottom: 15px">
                      <el-skeleton-item
                        variant="text"
                        style="width: 100%; margin-bottom: 8px"
                      />
                      <el-skeleton-item
                        variant="text"
                        style="width: 90%; margin-bottom: 8px"
                      />
                      <el-skeleton-item variant="text" style="width: 80%" />
                    </div>

                    <!-- 标签 -->
                    <div style="display: flex; gap: 8px; flex-wrap: wrap">
                      <el-skeleton-item
                        variant="text"
                        style="width: 80px; height: 24px; border-radius: 4px"
                      />

                    </div>
                  </div>
                </div>
</template>