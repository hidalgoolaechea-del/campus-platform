<template>
  <div class="relative" style="width: 550px; height: 400px;">
    <!-- Purple tall rectangle character - Back layer -->
    <div 
      ref="purpleRef"
      class="absolute bottom-0 transition-all duration-700 ease-in-out"
      :style="{
        left: '70px',
        width: '180px',
        height: (isTyping || isHidingPassword) ? '440px' : '400px',
        backgroundColor: '#6C3FF5',
        borderRadius: '10px 10px 0 0',
        zIndex: 1,
        transform: (passwordLength > 0 && showPassword)
          ? 'skewX(0deg)'
          : (isTyping || isHidingPassword)
            ? `skewX(${purplePos.bodySkew - 12}deg) translateX(40px)` 
            : `skewX(${purplePos.bodySkew}deg)`,
        transformOrigin: 'bottom center'
      }"
    >
      <!-- Eyes -->
      <div 
        class="absolute flex gap-8 transition-all duration-700 ease-in-out"
        :style="{
          left: (passwordLength > 0 && showPassword) ? '20px' : isLookingAtEachOther ? '55px' : `${45 + purplePos.faceX}px`,
          top: (passwordLength > 0 && showPassword) ? '35px' : isLookingAtEachOther ? '65px' : `${40 + purplePos.faceY}px`
        }"
      >
        <EyeBall 
          :size="18" 
          :pupilSize="7" 
          :maxDistance="5" 
          :eyeColor="'white'" 
          :pupilColor="'#2D2D2D'" 
          :isBlinking="isPurpleBlinking"
          :forceLookX="(passwordLength > 0 && showPassword) ? (isPurplePeeking ? 4 : -4) : isLookingAtEachOther ? 3 : undefined"
          :forceLookY="(passwordLength > 0 && showPassword) ? (isPurplePeeking ? 5 : -4) : isLookingAtEachOther ? 4 : undefined"
        />
        <EyeBall 
          :size="18" 
          :pupilSize="7" 
          :maxDistance="5" 
          :eyeColor="'white'" 
          :pupilColor="'#2D2D2D'" 
          :isBlinking="isPurpleBlinking"
          :forceLookX="(passwordLength > 0 && showPassword) ? (isPurplePeeking ? 4 : -4) : isLookingAtEachOther ? 3 : undefined"
          :forceLookY="(passwordLength > 0 && showPassword) ? (isPurplePeeking ? 5 : -4) : isLookingAtEachOther ? 4 : undefined"
        />
      </div>
    </div>

    <!-- Black tall rectangle character - Middle layer -->
    <div 
      ref="blackRef"
      class="absolute bottom-0 transition-all duration-700 ease-in-out"
      :style="{
        left: '240px',
        width: '120px',
        height: '310px',
        backgroundColor: '#2D2D2D',
        borderRadius: '8px 8px 0 0',
        zIndex: 2,
        transform: (passwordLength > 0 && showPassword)
          ? 'skewX(0deg)'
          : isLookingAtEachOther
            ? `skewX(${blackPos.bodySkew * 1.5 + 10}deg) translateX(20px)`
            : (isTyping || isHidingPassword)
              ? `skewX(${blackPos.bodySkew * 1.5}deg)` 
              : `skewX(${blackPos.bodySkew}deg)`,
        transformOrigin: 'bottom center'
      }"
    >
      <!-- Eyes -->
      <div 
        class="absolute flex gap-6 transition-all duration-700 ease-in-out"
        :style="{
          left: (passwordLength > 0 && showPassword) ? '10px' : isLookingAtEachOther ? '32px' : `${26 + blackPos.faceX}px`,
          top: (passwordLength > 0 && showPassword) ? '28px' : isLookingAtEachOther ? '12px' : `${32 + blackPos.faceY}px`
        }"
      >
        <EyeBall 
          :size="16" 
          :pupilSize="6" 
          :maxDistance="4" 
          :eyeColor="'white'" 
          :pupilColor="'#2D2D2D'" 
          :isBlinking="isBlackBlinking"
          :forceLookX="(passwordLength > 0 && showPassword) ? -4 : isLookingAtEachOther ? 0 : undefined"
          :forceLookY="(passwordLength > 0 && showPassword) ? -4 : isLookingAtEachOther ? -4 : undefined"
        />
        <EyeBall 
          :size="16" 
          :pupilSize="6" 
          :maxDistance="4" 
          :eyeColor="'white'" 
          :pupilColor="'#2D2D2D'" 
          :isBlinking="isBlackBlinking"
          :forceLookX="(passwordLength > 0 && showPassword) ? -4 : isLookingAtEachOther ? 0 : undefined"
          :forceLookY="(passwordLength > 0 && showPassword) ? -4 : isLookingAtEachOther ? -4 : undefined"
        />
      </div>
    </div>

    <!-- Orange semi-circle character - Front left -->
    <div 
      ref="orangeRef"
      class="absolute bottom-0 transition-all duration-700 ease-in-out"
      :style="{
        left: '0px',
        width: '240px',
        height: '200px',
        zIndex: 3,
        backgroundColor: '#FF9B6B',
        borderRadius: '120px 120px 0 0',
        transform: (passwordLength > 0 && showPassword) ? 'skewX(0deg)' : `skewX(${orangePos.bodySkew}deg)`,
        transformOrigin: 'bottom center'
      }"
    >
      <!-- Eyes - just pupils, no white -->
      <div 
        class="absolute flex gap-8 transition-all duration-200 ease-out"
        :style="{
          left: (passwordLength > 0 && showPassword) ? '50px' : `${82 + orangePos.faceX}px`,
          top: (passwordLength > 0 && showPassword) ? '85px' : `${90 + orangePos.faceY}px`
        }"
      >
        <Pupil :size="12" :maxDistance="5" :pupilColor="'#2D2D2D'" :forceLookX="(passwordLength > 0 && showPassword) ? -5 : undefined" :forceLookY="(passwordLength > 0 && showPassword) ? -4 : undefined" />
        <Pupil :size="12" :maxDistance="5" :pupilColor="'#2D2D2D'" :forceLookX="(passwordLength > 0 && showPassword) ? -5 : undefined" :forceLookY="(passwordLength > 0 && showPassword) ? -4 : undefined" />
      </div>
    </div>

    <!-- Yellow tall rectangle character - Front right -->
    <div 
      ref="yellowRef"
      class="absolute bottom-0 transition-all duration-700 ease-in-out"
      :style="{
        left: '310px',
        width: '140px',
        height: '230px',
        backgroundColor: '#E8D754',
        borderRadius: '70px 70px 0 0',
        zIndex: 4,
        transform: (passwordLength > 0 && showPassword) ? 'skewX(0deg)' : `skewX(${yellowPos.bodySkew}deg)`,
        transformOrigin: 'bottom center'
      }"
    >
      <!-- Eyes - just pupils, no white -->
      <div 
        class="absolute flex gap-6 transition-all duration-200 ease-out"
        :style="{
          left: (passwordLength > 0 && showPassword) ? '20px' : `${52 + yellowPos.faceX}px`,
          top: (passwordLength > 0 && showPassword) ? '35px' : `${40 + yellowPos.faceY}px`
        }"
      >
        <Pupil :size="12" :maxDistance="5" :pupilColor="'#2D2D2D'" :forceLookX="(passwordLength > 0 && showPassword) ? -5 : undefined" :forceLookY="(passwordLength > 0 && showPassword) ? -4 : undefined" />
        <Pupil :size="12" :maxDistance="5" :pupilColor="'#2D2D2D'" :forceLookX="(passwordLength > 0 && showPassword) ? -5 : undefined" :forceLookY="(passwordLength > 0 && showPassword) ? -4 : undefined" />
      </div>
      <!-- Horizontal line for mouth -->
      <div 
        class="absolute w-20 h-[4px] bg-[#2D2D2D] rounded-full transition-all duration-200 ease-out"
        :style="{
          left: (passwordLength > 0 && showPassword) ? '10px' : `${40 + yellowPos.faceX}px`,
          top: (passwordLength > 0 && showPassword) ? '88px' : `${88 + yellowPos.faceY}px`
        }"
      />
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted } from 'vue'
import Pupil from './Pupil.vue'
import EyeBall from './EyeBall.vue'

const props = defineProps({
  isTyping: {
    type: Boolean,
    default: false
  },
  showPassword: {
    type: Boolean,
    default: false
  },
  passwordLength: {
    type: Number,
    default: 0
  }
})

const mouseX = ref(0)
const mouseY = ref(0)
const isPurpleBlinking = ref(false)
const isBlackBlinking = ref(false)
const isLookingAtEachOther = ref(false)
const isPurplePeeking = ref(false)
const purpleRef = ref(null)
const blackRef = ref(null)
const yellowRef = ref(null)
const orangeRef = ref(null)

const handleMouseMove = (e) => {
  mouseX.value = e.clientX
  mouseY.value = e.clientY
}

const calculatePosition = (ref) => {
  if (!ref.value) return { faceX: 0, faceY: 0, bodySkew: 0 }

  const rect = ref.value.getBoundingClientRect()
  const centerX = rect.left + rect.width / 2
  const centerY = rect.top + rect.height / 3

  const deltaX = mouseX.value - centerX
  const deltaY = mouseY.value - centerY

  const faceX = Math.max(-15, Math.min(15, deltaX / 20))
  const faceY = Math.max(-10, Math.min(10, deltaY / 30))
  const bodySkew = Math.max(-6, Math.min(6, -deltaX / 120))

  return { faceX, faceY, bodySkew }
}

const purplePos = computed(() => calculatePosition(purpleRef))
const blackPos = computed(() => calculatePosition(blackRef))
const yellowPos = computed(() => calculatePosition(yellowRef))
const orangePos = computed(() => calculatePosition(orangeRef))

const isHidingPassword = computed(() => props.passwordLength > 0 && !props.showPassword)

// Blinking effect for purple character
let purpleBlinkTimeout = null
const schedulePurpleBlink = () => {
  const getRandomBlinkInterval = () => Math.random() * 4000 + 3000

  purpleBlinkTimeout = setTimeout(() => {
    isPurpleBlinking.value = true
    setTimeout(() => {
      isPurpleBlinking.value = false
      schedulePurpleBlink()
    }, 150)
  }, getRandomBlinkInterval())
}

// Blinking effect for black character
let blackBlinkTimeout = null
const scheduleBlackBlink = () => {
  const getRandomBlinkInterval = () => Math.random() * 4000 + 3000

  blackBlinkTimeout = setTimeout(() => {
    isBlackBlinking.value = true
    setTimeout(() => {
      isBlackBlinking.value = false
      scheduleBlackBlink()
    }, 150)
  }, getRandomBlinkInterval())
}

// Looking at each other animation when typing starts
let lookAtEachOtherTimeout = null
const handleTyping = (isTyping) => {
  if (isTyping) {
    isLookingAtEachOther.value = true
    lookAtEachOtherTimeout = setTimeout(() => {
      isLookingAtEachOther.value = false
    }, 800)
  } else {
    isLookingAtEachOther.value = false
    if (lookAtEachOtherTimeout) {
      clearTimeout(lookAtEachOtherTimeout)
    }
  }
}

// Purple sneaky peeking animation when typing password and it's visible
let peekTimeout = null
const handlePasswordChange = (passwordLength, showPassword) => {
  if (passwordLength > 0 && showPassword) {
    const schedulePeek = () => {
      peekTimeout = setTimeout(() => {
        isPurplePeeking.value = true
        setTimeout(() => {
          isPurplePeeking.value = false
        }, 800)
      }, Math.random() * 3000 + 2000)
    }

    schedulePeek()
  } else {
    isPurplePeeking.value = false
    if (peekTimeout) {
      clearTimeout(peekTimeout)
    }
  }
}

onMounted(() => {
  window.addEventListener('mousemove', handleMouseMove)
  schedulePurpleBlink()
  scheduleBlackBlink()
  handleTyping(props.isTyping)
  handlePasswordChange(props.passwordLength, props.showPassword)
})

onUnmounted(() => {
  window.removeEventListener('mousemove', handleMouseMove)
  if (purpleBlinkTimeout) {
    clearTimeout(purpleBlinkTimeout)
  }
  if (blackBlinkTimeout) {
    clearTimeout(blackBlinkTimeout)
  }
  if (lookAtEachOtherTimeout) {
    clearTimeout(lookAtEachOtherTimeout)
  }
  if (peekTimeout) {
    clearTimeout(peekTimeout)
  }
})
</script>

<style scoped>
.gap-6 {
  gap: 1.5rem;
}

.gap-8 {
  gap: 2rem;
}

.w-20 {
  width: 5rem;
}

.h-\[4px\] {
  height: 4px;
}

.bg-\[\#2D2D2D\] {
  background-color: #2D2D2D;
}

.rounded-full {
  border-radius: 9999px;
}

.transition-all {
  transition-property: all;
  transition-timing-function: cubic-bezier(0.4, 0, 0.2, 1);
}

.duration-200 {
  transition-duration: 200ms;
}

.duration-700 {
  transition-duration: 700ms;
}

.ease-in-out {
  transition-timing-function: cubic-bezier(0.4, 0, 0.2, 1);
}

.ease-out {
  transition-timing-function: cubic-bezier(0, 0, 0.2, 1);
}

.absolute {
  position: absolute;
}

.bottom-0 {
  bottom: 0;
}

.left-0 {
  left: 0;
}

.flex {
  display: flex;
}

.z-1 {
  z-index: 1;
}

.z-2 {
  z-index: 2;
}

.z-3 {
  z-index: 3;
}

.z-4 {
  z-index: 4;
}
</style>