import { useState, useEffect } from 'react'
import axios from 'axios'

const API_BASE = import.meta.env.VITE_API_URL || 'http://localhost:9081/api/v1/marketplace'

export default function AdminPortal() {
    const [apis, setApis] = useState([])
    const [loading, setLoading] = useState(true)
    const [formData, setFormData] = useState({
        name: '',
        contextPath: '',
        targetUrl: '',
        openApiSpec: ''
    })

    const fetchApis = async () => {
        try {
            const res = await axios.get(`${API_BASE}/apis`)
            setApis(res.data)
        } catch (err) {
            console.error("Failed to fetch APIs", err)
        } finally {
            setLoading(false)
        }
    }

    useEffect(() => {
        fetchApis()
    }, [])

    const handleChange = (e) => {
        setFormData({ ...formData, [e.target.name]: e.target.value })
    }

    const handleSubmit = async (e) => {
        e.preventDefault()
        try {
            await axios.post(`${API_BASE}/publish`, formData)
            alert('API Published Successfully!')
            setFormData({ name: '', contextPath: '', targetUrl: '', openApiSpec: '' })
            fetchApis()
        } catch (err) {
            alert('Failed to publish API')
            console.error(err)
        }
    }

    return (
        <div className="container">
            <div className="card">
                <h2>Publish New API</h2>
                <form onSubmit={handleSubmit}>
                    <div className="grid">
                        <div className="field-group">
                            <label>API Name</label>
                            <input
                                name="name"
                                value={formData.name}
                                onChange={handleChange}
                                placeholder="e.g. User Service"
                                required
                            />
                        </div>
                        <div className="field-group">
                            <label>Context Path</label>
                            <input
                                name="contextPath"
                                value={formData.contextPath}
                                onChange={handleChange}
                                placeholder="e.g. /users"
                                required
                            />
                        </div>
                    </div>

                    <div className="field-group">
                        <label>Target URL</label>
                        <input
                            name="targetUrl"
                            value={formData.targetUrl}
                            onChange={handleChange}
                            placeholder="e.g. http://user-service:8081"
                            required
                        />
                    </div>

                    <div className="field-group">
                        <label>OpenAPI Spec (JSON/YAML)</label>
                        <textarea
                            name="openApiSpec"
                            value={formData.openApiSpec}
                            onChange={handleChange}
                            rows={6}
                            placeholder="Paste OpenAPI spec here..."
                        />
                    </div>

                    <button type="submit" className="primary">Publish API</button>
                </form>
            </div>

            <div className="card">
                <h2>Published APIs</h2>
                {loading ? <p>Loading...</p> : (
                    <div className="grid">
                        {apis.map(api => (
                            <div key={api.id} className="card" style={{ border: '1px solid var(--border-color)', background: 'rgba(0,0,0,0.2)' }}>
                                <h3>{api.name} <span className="badge success">{api.version}</span></h3>
                                <p style={{ color: '#94a3b8', fontSize: '0.9em' }}>ID: {api.id}</p>
                                <div style={{ marginTop: '1rem', display: 'grid', gap: '0.5rem' }}>
                                    <div><strong>Context:</strong> {api.contextPath}</div>
                                    <div><strong>Target:</strong> {api.targetUrl}</div>
                                </div>
                            </div>
                        ))}
                        {apis.length === 0 && <p style={{ color: '#64748b' }}>No APIs published yet.</p>}
                    </div>
                )}
            </div>
        </div>
    )
}
