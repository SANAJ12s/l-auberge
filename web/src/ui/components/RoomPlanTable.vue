<script setup>
defineProps({
  rooms: { type: Array, default: () => [] },
  isLoading: { type: Boolean, default: false },
  error: { type: String, default: null },
})
</script>

<template>
  <section>
    <h2>Room plan</h2>
    <p v-if="isLoading">loading...</p>
    <p v-else-if="error" role="alert">{{ error }}</p>
    <table v-else-if="rooms.length">
      <thead>
        <tr>
          <th>Room</th>
          <th>Atmosphere</th>
          <th>Gravity</th>
          <th>Temperature</th>
          <th>Places (free/total)</th>
          <th>Cleaned last night</th>
          <th>Occupants</th>
        </tr>
      </thead>
      <tbody>
        <tr v-for="room in rooms" :key="room.roomNumber">
          <td>{{ room.roomNumber }}</td>
          <td>{{ room.atmosphere }}</td>
          <td>{{ room.gravity }}</td>
          <td>{{ room.temperature }}</td>
          <td>{{ room.freePlaces }} / {{ room.capacity }}</td>
          <td>{{ room.cleanedLastNight == null ? '-' : room.cleanedLastNight ? 'Yes' : 'No' }}</td>
          <td>
            <ul>
              <li v-for="occupant in room.occupants" :key="occupant.existenceNumber">
                {{ occupant.travellerName }} (#{{ occupant.existenceNumber }})
              </li>
            </ul>
          </td>
        </tr>
      </tbody>
    </table>
    <p v-else>No rooms yet.</p>
  </section>
</template>
