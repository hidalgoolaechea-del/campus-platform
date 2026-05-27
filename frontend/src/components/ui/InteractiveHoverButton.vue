<template>
  <button
    :type="type"
    :disabled="disabled"
    @click="onClick"
    class="relative inline-flex items-center justify-center px-6 py-3 overflow-hidden font-medium transition-all duration-300 ease-in-out bg-white rounded-lg shadow-md group hover:shadow-lg disabled:opacity-50 disabled:cursor-not-allowed"
  >
    <!-- Text with gradient -->
    <span class="relative w-full text-left text-gray-900 transition-colors duration-300 ease-in-out group-hover:text-white">
      {{ text }}
    </span>

    <!-- Left bottom overlay -->
    <span class="absolute bottom-0 left-0 block h-0.5 w-0 transition-all duration-300 origin-left bg-gradient-to-r from-blue-500 to-purple-600 group-hover:w-full"></span>

    <!-- Right bottom overlay -->
    <span class="absolute bottom-0 right-0 block h-0.5 w-0 transition-all duration-300 origin-right bg-gradient-to-l from-blue-500 to-purple-600 group-hover:w-full"></span>

    <!-- Left top overlay -->
    <span class="absolute top-0 left-0 block h-0.5 w-0 transition-all duration-300 origin-right bg-gradient-to-r from-blue-500 to-purple-600 group-hover:w-full"></span>

    <!-- Right top overlay -->
    <span class="absolute top-0 right-0 block h-0.5 w-0 transition-all duration-300 origin-left bg-gradient-to-l from-blue-500 to-purple-600 group-hover:w-full"></span>

    <!-- Left bottom ripple -->
    <span class="absolute bottom-0 left-0 w-0 h-0 transition-all duration-500 ease-out bg-gradient-to-r from-blue-500/20 to-purple-600/20 rounded-full group-hover:w-full group-hover:h-40"></span>

    <!-- Right bottom ripple -->
    <span class="absolute bottom-0 right-0 w-0 h-0 transition-all duration-500 ease-out bg-gradient-to-l from-blue-500/20 to-purple-600/20 rounded-full group-hover:w-full group-hover:h-40"></span>

    <!-- Icon -->
    <span v-if="icon" class="absolute right-4 flex items-center justify-center w-5 h-5 text-gray-900 transition-colors duration-300 ease-in-out group-hover:text-white">
      <slot name="icon">
        {{ icon }}
      </slot>
    </span>
  </button>
</template>

<script setup>
import { defineProps, defineEmits } from 'vue'

const props = defineProps({
  type: {
    type: String,
    default: 'button'
  },
  text: {
    type: String,
    required: true
  },
  disabled: {
    type: Boolean,
    default: false
  },
  icon: {
    type: Object,
    default: null
  }
})

const emit = defineEmits(['click'])

const onClick = (event) => {
  if (!props.disabled) {
    emit('click', event)
  }
}
</script>

<style scoped>
button {
  position: relative;
  overflow: hidden;
  transition: all 0.3s ease-in-out;
}

button:hover {
  transform: translateY(-2px);
}

button:active {
  transform: translateY(0);
}
</style>