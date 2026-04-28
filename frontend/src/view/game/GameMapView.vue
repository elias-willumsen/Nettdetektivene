<script setup lang="ts">

</script>

<template>
  <section class="profile-page">
    <div class="game-map-view">
      <h1>Spill kart</h1>
      <p>Midlertidig spill kart for ruting</p>

      <div class="stop-points">
        <button
          class="stop-point-button"
          @click="$router.push('/gamePostOffice')"
        >
          Gå til Postkontoret
        </button>
        <button
            class="stop-point-button"
            @click="$router.push('/gameNewsQuarter')"
        >
          Gå til Nyhetskvartalet
        </button>
        <button
            class="stop-point-button"
            @click="$router.push('/gamePhotographer')"
        >
          Gå til Fotografen
        </button>

        <button
          class="stop-point-button"
          @click="$router.push('/gameDataCenter')"
        >
          Gå til Datasenteret
        </button>
      </div>
    </div>
  </section>
</template>

<style scoped>
.game-map-view {
  max-width: 900px;
  margin: 0 auto;
  padding: 24px 0;
  display: flex;
  flex-direction: column;
  gap: 20px;
}

h1 {
  margin: 0;
  font-size: 2rem;
  color: #7a5c00;
}

p {
  margin: 0;
  font-size: 1rem;
  color: #4f4f4f;
}

.stop-points {
  display: flex;
  flex-wrap: wrap;
  gap: 16px;
}

.stop-point-button {
  padding: 14px 20px;
  border: 2px solid #d8c98f;
  border-radius: 14px;
  background: #fffaf0;
  font-size: 1rem;
  font-weight: 700;
  color: #7a5c00;
  cursor: pointer;
  transition: 0.15s ease;
}

.stop-point-button:hover {
  background: #fff3c4;
  border-color: #caa400;
}
</style>