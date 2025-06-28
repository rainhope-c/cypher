import axios from 'axios';

const API_BASE_URL = 'http://localhost:8080/api/mongo';

export const importJsonToMongo = async (file, mongoUri, dbName, collectionName) => {
    const formData = new FormData();
    formData.append('file', file);

    if (mongoUri) formData.append('mongoUri', mongoUri);
    if (dbName) formData.append('dbName', dbName);
    if (collectionName) formData.append('collectionName', collectionName);

    try {
        const response = await axios.post(`${API_BASE_URL}/import`, formData, {
            headers: {
                'Content-Type': 'multipart/form-data'
            }
        });
        return response.data;
    } catch (error) {
        throw new Error(error.response?.data || '导入失败');
    }
};