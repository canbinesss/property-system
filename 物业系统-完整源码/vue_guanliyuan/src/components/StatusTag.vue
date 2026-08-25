<template><span class="status-tag" :class="type"><slot>{{ text }}</slot></span></template>
<script setup>defineProps({ text: String, type: { type: String, default: 'info' } })</script>
