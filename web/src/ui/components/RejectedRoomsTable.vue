<script setup>
defineProps({
  rejectedRooms: { type: Array, default: () => [] },
  isLoading: { type: Boolean, default: false },
  error: { type: String, default: null },
})
</script>

<template>
  <section>
    <h2>Rejected rooms</h2>
    <p v-if="isLoading">loading...</p>
    <p v-else-if="error" role="alert">{{ error }}</p>
    <table v-else-if="rejectedRooms.length">
      <thead>
        <tr>
          <th>Room</th>
          <th>Operation</th>
          <th>Reason</th>
          <th>Night</th>
        </tr>
      </thead>
      <tbody>
        <tr v-for="(rejection, index) in rejectedRooms" :key="index">
          <td>{{ rejection.roomNumber }}</td>
          <td>{{ rejection.operation }}</td>
          <td>{{ rejection.reason }}</td>
          <td>{{ rejection.rejectedNight }}</td>
        </tr>
      </tbody>
    </table>
    <p v-else>No rejections yet.</p>
  </section>
</template>
