const express = require('express')
const mongoose = require('mongoose')
const cors = require('cors')

const app = express()
const PORT = 3001

// 使用您的连接信息
const mongoUri = "mongodb://admin:123456@8.148.74.44:27017/admin?authSource=admin"
const dbName = "cypher_db"
const collectionName = "news"

// 连接 MongoDB
mongoose.connect(mongoUri, {
    dbName: dbName,
    useNewUrlParser: true,
    useUnifiedTopology: true
})
    .then(() => console.log('MongoDB connected successfully'))
    .catch(err => console.error('MongoDB connection error:', err))

// 定义数据模型
const newsSchema = new mongoose.Schema({
    date: String,
    source: String,
    title: { type: String, minLength: 5, maxLength: 200 },
    content: String,
    url: { type: String, match: /^https?:\/\/[^\s/$.?#].[^\s]*$/ },
    createdAt: { type: Date, default: Date.now }
})

const News = mongoose.model(collectionName, newsSchema)

// 中间件
app.use(cors())
app.use(express.json())

// API 路由
app.get('/api/news', async (req, res) => {
    try {
        const { page = 1, pageSize = 10, search = '', startDate, endDate } = req.query

        const query = {}
        if (search) {
            query.$or = [
                { title: { $regex: search, $options: 'i' } },
                { content: { $regex: search, $options: 'i' } }
            ]
        }

        if (startDate && endDate) {
            query.date = {
                $gte: new Date(startDate),
                $lte: new Date(endDate)
            }
        }

        const total = await News.countDocuments(query)
        const items = await News.find(query)
            .skip((page - 1) * pageSize)
            .limit(parseInt(pageSize))
            .sort({ createdAt: -1 })

        res.json({ total, items })
    } catch (err) {
        res.status(500).json({ error: err.message })
    }
})

app.post('/api/news', async (req, res) => {
    try {
        const newsItem = new News(req.body)
        await newsItem.save()
        res.status(201).json(newsItem)
    } catch (err) {
        res.status(400).json({ error: err.message })
    }
})

app.put('/api/news/:id', async (req, res) => {
    try {
        const updatedItem = await News.findByIdAndUpdate(
            req.params.id,
            req.body,
            { new: true }
        )
        res.json(updatedItem)
    } catch (err) {
        res.status(400).json({ error: err.message })
    }
})

app.delete('/api/news/:id', async (req, res) => {
    try {
        await News.findByIdAndDelete(req.params.id)
        res.json({ message: 'Item deleted successfully' })
    } catch (err) {
        res.status(400).json({ error: err.message })
    }
})

// 启动服务
app.listen(PORT, () => {
    console.log(`Server running on http://localhost:${PORT}`)
})