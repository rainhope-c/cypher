<template>
  <div class="mongo-importer">
    <h2>MongoDB 数据导入</h2>

    <div class="form-group">
      <label for="jsonFile">JSON 文件:</label>
      <input
          type="file"
          id="jsonFile"
          accept=".json"
          @change="handleFileChange"
      >
    </div>

    <div class="form-group">
      <label for="mongoUri">MongoDB 连接字符串:</label>
      <input
          type="text"
          id="mongoUri"
          v-model="mongoUri"
          placeholder="mongodb://admin:123456@8.148.74.44:27017/admin?authSource=admin"
      >
    </div>

    <div class="form-group">
      <label for="dbName">数据库名称:</label>
      <input
          type="text"
          id="dbName"
          v-model="dbName"
          placeholder="cypher_db"
      >
    </div>

    <div class="form-group">
      <label for="collectionName">集合名称:</label>
      <input
          type="text"
          id="collectionName"
          v-model="collectionName"
          placeholder="news"
      >
    </div>

    <button
        @click="importData"
        :disabled="!selectedFile || isImporting"
    >
      {{ isImporting ? '导入中...' : '开始导入' }}
    </button>

    <div v-if="message" class="message" :class="{ error: isError }">
      {{ message }}
    </div>
  </div>
</template>

<script>
import { ref } from 'vue';
import { importJsonToMongo } from '@/api/mongoApi';

export default {
  name: 'MongoImporter',
  setup() {
    const selectedFile = ref(null);
    const mongoUri = ref('mongodb://admin:123456@8.148.74.44:27017/admin?authSource=admin');
    const dbName = ref('cypher_db');
    const collectionName = ref('news');
    const isImporting = ref(false);
    const message = ref('');
    const isError = ref(false);

    const handleFileChange = (event) => {
      selectedFile.value = event.target.files[0];
    };

    const importData = async () => {
      if (!selectedFile.value) {
        showMessage('请选择JSON文件', true);
        return;
      }

      isImporting.value = true;
      message.value = '';
      isError.value = false;

      try {
        const result = await importJsonToMongo(
            selectedFile.value,
            mongoUri.value,
            dbName.value,
            collectionName.value
        );
        showMessage(result, false);
      } catch (error) {
        showMessage(error.message, true);
      } finally {
        isImporting.value = false;
      }
    };

    const showMessage = (msg, error) => {
      message.value = msg;
      isError.value = error;
    };

    return {
      selectedFile,
      mongoUri,
      dbName,
      collectionName,
      isImporting,
      message,
      isError,
      handleFileChange,
      importData
    };
  }
};
</script>

<style scoped>
.mongo-importer {
  max-width: 600px;
  margin: 0 auto;
  padding: 20px;
  border: 1px solid #ddd;
  border-radius: 8px;
}

.form-group {
  margin-bottom: 15px;
}

label {
  display: block;
  margin-bottom: 5px;
  font-weight: bold;
}

input[type="text"],
input[type="file"] {
  width: 100%;
  padding: 8px;
  border: 1px solid #ddd;
  border-radius: 4px;
}

button {
  background-color: #4CAF50;
  color: white;
  padding: 10px 15px;
  border: none;
  border-radius: 4px;
  cursor: pointer;
}

button:disabled {
  background-color: #cccccc;
  cursor: not-allowed;
}

.message {
  margin-top: 15px;
  padding: 10px;
  border-radius: 4px;
}

.message.error {
  background-color: #ffdddd;
  color: #d32f2f;
}

.message:not(.error) {
  background-color: #ddffdd;
  color: #388e3c;
}
</style>