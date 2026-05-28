<template>
  <div class="app-container" :style="spotlightStyle">
    <div class="bg-blobs" aria-hidden="true">
      <div class="bg-blob blob-1"></div>
      <div class="bg-blob blob-2"></div>
      <div class="bg-blob blob-3"></div>
      <div class="bg-blob blob-4"></div>
    </div>
    <div class="floating-particles" aria-hidden="true">
      <span v-for="i in 16" :key="i" class="particle" :style="particleStyle(i)"></span>
    </div>
    <div class="app-content">
      <router-view v-slot="{ Component }">
        <transition name="fade-slide" mode="out-in">
          <component :is="Component" />
        </transition>
      </router-view>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted } from 'vue'

const mouseX = ref(0)
const mouseY = ref(0)

const handleMouseMove = (e) => {
  mouseX.value = e.clientX
  mouseY.value = e.clientY
}

const spotlightStyle = computed(() => ({
  '--mouse-x': `${mouseX.value}px`,
  '--mouse-y': `${mouseY.value}px`
}))

const particleStyle = (i) => {
  const hue = (i * 30 + 200) % 360
  return {
    '--delay': `${(i * 2.7) % 14}s`,
    '--duration': `${12 + (i % 8)}s`,
    '--size': `${4 + (i % 5)}px`,
    '--left': `${(i * 8.3 + 5) % 95}%`,
    '--hue': `${hue}`,
    '--drift': `${-40 + (i % 3) * 40}px`
  }
}

onMounted(() => {
  window.addEventListener('mousemove', handleMouseMove, { passive: true })
})

onUnmounted(() => {
  window.removeEventListener('mousemove', handleMouseMove)
})
</script>

<style lang="scss">
@import './styles/index.scss';

.app-container {
  position: relative;
  --mouse-x: 50vw;
  --mouse-y: 50vh;
}

.app-content {
  position: relative;
  z-index: 2;
  isolation: isolate;
}

.app-container::after {
  content: '';
  position: fixed;
  inset: 0;
  z-index: 1;
  pointer-events: none;
  background: radial-gradient(
    circle 600px at var(--mouse-x) var(--mouse-y),
    rgba(108, 130, 216, 0.12),
    rgba(155, 92, 255, 0.06) 35%,
    transparent 65%
  );
  transition: background 0.8s ease-out;
}

:root[data-theme='dark'] .app-container::after {
  background: radial-gradient(
    circle 600px at var(--mouse-x) var(--mouse-y),
    rgba(127, 150, 239, 0.14),
    rgba(139, 92, 246, 0.08) 35%,
    transparent 65%
  );
}

.bg-blobs {
  position: fixed;
  inset: 0;
  z-index: 0;
  pointer-events: none;
  overflow: hidden;
}

.bg-blob {
  position: absolute;
  border-radius: 50%;
  transform: translate3d(0, 0, 0);
  backface-visibility: hidden;

  &.blob-1 {
    width: 620px;
    height: 620px;
    top: -12%;
    left: -10%;
    background: linear-gradient(135deg, rgba(108, 130, 216, 0.55), rgba(79, 124, 255, 0.38));
    filter: blur(100px);
    animation: blobOrbit1 20s ease-in-out infinite;
  }

  &.blob-2 {
    width: 520px;
    height: 520px;
    top: 18%;
    right: -8%;
    background: linear-gradient(225deg, rgba(155, 92, 255, 0.45), rgba(111, 91, 255, 0.3));
    filter: blur(90px);
    animation: blobOrbit2 25s ease-in-out infinite;
  }

  &.blob-3 {
    width: 450px;
    height: 450px;
    bottom: -10%;
    left: 22%;
    background: linear-gradient(315deg, rgba(195, 167, 122, 0.4), rgba(105, 165, 167, 0.3));
    filter: blur(80px);
    animation: blobOrbit3 23s ease-in-out infinite;
  }

  &.blob-4 {
    width: 350px;
    height: 350px;
    top: 45%;
    left: 55%;
    background: linear-gradient(180deg, rgba(79, 159, 127, 0.32), rgba(47, 155, 195, 0.25));
    filter: blur(75px);
    animation: blobOrbit4 28s ease-in-out infinite;
  }
}

@keyframes blobOrbit1 {
  0%   { transform: translate3d(0, 0, 0) scale(1) rotate(0deg); }
  25%  { transform: translate3d(70px, 35px, 0) scale(1.08) rotate(2deg); }
  50%  { transform: translate3d(20px, -25px, 0) scale(0.94) rotate(-1deg); }
  75%  { transform: translate3d(-40px, -45px, 0) scale(1.04) rotate(1deg); }
  100% { transform: translate3d(0, 0, 0) scale(1) rotate(0deg); }
}

@keyframes blobOrbit2 {
  0%   { transform: translate3d(0, 0, 0) scale(1) rotate(0deg); }
  30%  { transform: translate3d(-55px, -40px, 0) scale(1.06) rotate(-2deg); }
  60%  { transform: translate3d(35px, 25px, 0) scale(0.93) rotate(1deg); }
  100% { transform: translate3d(0, 0, 0) scale(1) rotate(0deg); }
}

@keyframes blobOrbit3 {
  0%   { transform: translate3d(0, 0, 0) scale(1) rotate(0deg); }
  35%  { transform: translate3d(50px, -35px, 0) scale(1.05) rotate(1.5deg); }
  70%  { transform: translate3d(-45px, 20px, 0) scale(0.96) rotate(-1.5deg); }
  100% { transform: translate3d(0, 0, 0) scale(1) rotate(0deg); }
}

@keyframes blobOrbit4 {
  0%   { transform: translate3d(0, 0, 0) scale(1) rotate(0deg); }
  40%  { transform: translate3d(-60px, 50px, 0) scale(1.1) rotate(2deg); }
  80%  { transform: translate3d(40px, -30px, 0) scale(0.9) rotate(-2deg); }
  100% { transform: translate3d(0, 0, 0) scale(1) rotate(0deg); }
}

.floating-particles {
  position: fixed;
  inset: 0;
  z-index: 0;
  pointer-events: none;
  overflow: hidden;
}

.particle {
  position: absolute;
  bottom: -10px;
  left: var(--left);
  width: var(--size);
  height: var(--size);
  border-radius: 50%;
  background: hsla(var(--hue), 70%, 68%, 0.4);
  box-shadow: 0 0 8px 3px hsla(var(--hue), 70%, 68%, 0.2);
  animation: particleRise var(--duration) var(--delay) linear infinite;
  opacity: 0;
}

@keyframes particleRise {
  0% {
    transform: translateY(0) translateX(0) scale(0);
    opacity: 0;
  }
  10% {
    opacity: 0.7;
  }
  80% {
    opacity: 0.3;
  }
  100% {
    transform: translateY(-100vh) translateX(var(--drift)) scale(1.2);
    opacity: 0;
  }
}

:root[data-theme='dark'] {
  .bg-blob {
    &.blob-1 {
      background: linear-gradient(135deg, rgba(127, 150, 239, 0.3), rgba(93, 134, 240, 0.2));
    }
    &.blob-2 {
      background: linear-gradient(225deg, rgba(139, 92, 246, 0.25), rgba(124, 58, 237, 0.17));
    }
    &.blob-3 {
      background: linear-gradient(315deg, rgba(207, 176, 133, 0.2), rgba(114, 180, 182, 0.15));
    }
    &.blob-4 {
      background: linear-gradient(180deg, rgba(74, 163, 196, 0.18), rgba(79, 159, 127, 0.14));
    }
  }

  .particle {
    background: hsla(var(--hue), 50%, 60%, 0.2);
    box-shadow: 0 0 6px 2px hsla(var(--hue), 50%, 60%, 0.08);
  }
}

@media (max-width: 768px) {
  .app-container::after {
    background: radial-gradient(
      circle 350px at var(--mouse-x) var(--mouse-y),
      rgba(108, 130, 216, 0.04),
      transparent 50%
    );
  }

  .bg-blob {
    &.blob-1 { width: 320px; height: 320px; top: -12%; left: -20%; }
    &.blob-2 { width: 260px; height: 260px; top: 35%; right: -25%; }
    &.blob-3 { display: none; }
    &.blob-4 { display: none; }
  }

  .particle:nth-child(n+10) { display: none; }
}

@media (prefers-reduced-motion: reduce) {
  .bg-blob,
  .particle {
    animation: none !important;
  }
  .app-container::after {
    display: none;
  }
}
</style>
