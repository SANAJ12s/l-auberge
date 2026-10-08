<script setup>
defineProps({
  items: { type: Array, default: () => [] },
  isLoading: { type: Boolean, default: false },
  error: { type: String, default: null },
})
</script>

<template>
  <section>
    <h2>Pantry</h2>
    <p v-if="isLoading">loading...</p>
    <p v-else-if="error" role="alert">{{ error }}</p>
    <table v-else-if="items.length">
      <thead>
        <tr>
          <th>Food type</th>
          <th>Stocked / Max</th>
          <th>Discarded</th>
          <th>Overflowed</th>
          <th>Shipments</th>
        </tr>
      </thead>
      <tbody>
        <tr v-for="item in items" :key="item.foodType">
          <td>{{ item.foodType }}</td>
          <td>{{ item.stockedQuantity }} / {{ item.maxCapacity }}</td>
          <td>{{ item.totalDiscarded }}</td>
          <td>{{ item.totalOverflowed }}</td>
          <td>
            <ul>
              <li v-for="(shipment, index) in item.shipments" :key="index">
                {{ shipment.quantity }} stocked night {{ shipment.stockedAtNight }}
                <template v-if="shipment.discardedAtNight !== null">
                  — discarded night {{ shipment.discardedAtNight }}
                </template>
              </li>
            </ul>
          </td>
        </tr>
      </tbody>
    </table>
    <p v-else>No pantry data.</p>
  </section>
</template>
