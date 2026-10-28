<script setup>
defineProps({
  orders: { type: Array, default: () => [] },
})
</script>

<template>
  <section>
    <h2>Orders</h2>
    <table v-if="orders.length">
      <thead>
        <tr>
          <th>Food type</th>
          <th>Quantity</th>
          <th>Ordered at night</th>
          <th>Delivery night</th>
        </tr>
      </thead>
      <tbody>
        <tr v-for="(order, index) in orders" :key="index">
          <td>{{ order.foodType }}</td>
          <td>{{ order.quantity }}</td>
          <td>{{ order.orderedAtNight }}</td>
          <td>{{ order.deliveryNight }}</td>
        </tr>
      </tbody>
    </table>
    <p v-else>No orders yet.</p>
  </section>
</template>
