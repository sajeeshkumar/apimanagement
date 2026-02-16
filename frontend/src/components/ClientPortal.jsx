import { useState, useEffect } from 'react'
import axios from 'axios'

const API_BASE = import.meta.env.VITE_API_URL || 'http://localhost:9081/api/v1/marketplace'

export default function ClientPortal() {
    const [apis, setApis] = useState([])
    const [clients, setClients] = useState([])
    const [subscriptions, setSubscriptions] = useState([])

    // Registration form
    const [clientName, setClientName] = useState('')
    const [newClientCreds, setNewClientCreds] = useState(null) // { clientId, clientSecret, name }

    // Subscription form
    const [selectedClient, setSelectedClient] = useState('')
    const [selectedApi, setSelectedApi] = useState('')
    const [slaTier, setSlaTier] = useState('GOLD')

    // UI Feedback
    const [errorMsg, setErrorMsg] = useState('')
    const [successMsg, setSuccessMsg] = useState('')

    // Clear messages after 5 seconds
    useEffect(() => {
        if (errorMsg || successMsg) {
            const timer = setTimeout(() => {
                setErrorMsg('')
                setSuccessMsg('')
            }, 5000)
            return () => clearTimeout(timer)
        }
    }, [errorMsg, successMsg])

    const fetchData = async () => {
        try {
            const [apisRes, clientsRes, subsRes] = await Promise.all([
                axios.get(`${API_BASE}/apis`),
                axios.get(`${API_BASE}/clients`),
                axios.get(`${API_BASE}/subscriptions`)
            ])
            setApis(apisRes.data)
            setClients(clientsRes.data)
            setSubscriptions(subsRes.data)

            // select first client default if not set
            if (clientsRes.data.length > 0 && !selectedClient) {
                setSelectedClient(clientsRes.data[0].clientId)
            }
        } catch (err) {
            console.error("Failed to fetch data", err)
            setErrorMsg("Failed to load data. Is the backend running?")
        }
    }

    useEffect(() => {
        fetchData()
    }, [])

    const handleRegister = async (e) => {
        e.preventDefault()
        setErrorMsg('')
        setSuccessMsg('')
        try {
            const res = await axios.post(`${API_BASE}/register-client`, {
                name: clientName,
                ownerId: 'user-123' // mocked for now
            })
            setNewClientCreds(res.data)
            setClientName('')
            setSuccessMsg('Client registered successfully!')
            fetchData()
        } catch (err) {
            setErrorMsg('Registration Failed: ' + (err.response?.data?.message || err.message))
        }
    }

    const handleSubscribe = async (e) => {
        e.preventDefault()
        setErrorMsg('')
        setSuccessMsg('')
        if (!selectedClient || !selectedApi) {
            setErrorMsg('Please select both a client and an API')
            return;
        }
        try {
            await axios.post(`${API_BASE}/subscribe`, {
                clientId: selectedClient,
                apiId: selectedApi,
                slaTier: slaTier
            })
            setSuccessMsg('Subscribed Successfully!')
            fetchData()
        } catch (err) {
            setErrorMsg('Subscription Failed: ' + (err.response?.data?.message || err.message))
        }
    }

    return (
        <div className="container">
            {/* Global Alerts */}
            {errorMsg && (
                <div style={{ padding: '1rem', background: 'rgba(239, 68, 68, 0.1)', border: '1px solid #ef4444', color: '#ef4444', borderRadius: '8px', marginBottom: '1rem' }}>
                    <strong>Error:</strong> {errorMsg}
                </div>
            )}
            {successMsg && (
                <div style={{ padding: '1rem', background: 'rgba(16, 185, 129, 0.1)', border: '1px solid #10b981', color: '#10b981', borderRadius: '8px', marginBottom: '1rem' }}>
                    {successMsg}
                </div>
            )}

            {/* Credentials Modal/Alert */}
            {newClientCreds && (
                <div className="card" style={{ border: '1px solid #10b981', background: 'rgba(16, 185, 129, 0.1)', marginBottom: '2rem' }}>
                    <h3 style={{ color: '#10b981', marginTop: 0 }}>🎉 App Registered Successfully!</h3>
                    <p>Please save these credentials securely. They will not be shown again.</p>
                    <div style={{ background: '#0f172a', padding: '1rem', borderRadius: '4px', fontFamily: 'monospace', margin: '1rem 0' }}>
                        <div><strong>App Name:</strong> {newClientCreds.name}</div>
                        <div><strong>Client ID:</strong> {newClientCreds.clientId}</div>
                        <div><strong>Client Secret:</strong> {newClientCreds.clientSecret}</div>
                    </div>
                    <button onClick={() => setNewClientCreds(null)}>Dismiss</button>
                </div>
            )}

            <div className="grid">
                {/* LEFT COLUMN: Manage Apps & Subscriptions */}
                <div style={{ display: 'flex', flexDirection: 'column', gap: '2rem' }}>

                    {/* MY APPS */}
                    <div className="card">
                        <h2>My Apps</h2>
                        <div style={{ overflowX: 'auto' }}>
                            <table style={{ width: '100%', borderCollapse: 'collapse' }}>
                                <thead>
                                    <tr style={{ textAlign: 'left', borderBottom: '1px solid #334155' }}>
                                        <th style={{ padding: '0.5rem' }}>Name</th>
                                        <th style={{ padding: '0.5rem' }}>Client ID</th>
                                    </tr>
                                </thead>
                                <tbody>
                                    {clients.map(c => (
                                        <tr key={c.clientId} style={{ borderBottom: '1px solid rgba(255,255,255,0.05)' }}>
                                            <td style={{ padding: '0.5rem' }}>{c.name}</td>
                                            <td style={{ padding: '0.5rem', fontFamily: 'monospace', fontSize: '0.9em', color: '#94a3b8' }}>{c.clientId}</td>
                                        </tr>
                                    ))}
                                    {clients.length === 0 && <tr><td colSpan="2" style={{ padding: '1rem', color: '#64748b' }}>No apps registered.</td></tr>}
                                </tbody>
                            </table>
                        </div>

                        <h3 style={{ marginTop: '1.5rem', fontSize: '1rem', color: '#94a3b8' }}>Register New App</h3>
                        <form onSubmit={handleRegister} style={{ display: 'flex', gap: '0.5rem' }}>
                            <input
                                value={clientName}
                                onChange={e => setClientName(e.target.value)}
                                placeholder="New App Name"
                                required
                                style={{ flex: 1 }}
                            />
                            <button type="submit">Register</button>
                        </form>
                    </div>

                    {/* SUBSCRIBE */}
                    <div className="card">
                        <h2>Subscribe to API</h2>
                        <form onSubmit={handleSubscribe}>
                            <div className="field-group">
                                <label>Select Your App</label>
                                <select value={selectedClient} onChange={e => setSelectedClient(e.target.value)}>
                                    <option value="">-- Select App --</option>
                                    {clients.map(c => <option key={c.clientId} value={c.clientId}>{c.name}</option>)}
                                </select>
                            </div>

                            <div className="field-group">
                                <label>Selected API</label>
                                <input value={apis.find(a => a.id === selectedApi)?.name || 'Select from Marketplace ->'} disabled />
                                <input type="hidden" value={selectedApi} />
                            </div>

                            <div className="field-group">
                                <label>SLA Tier</label>
                                <select value={slaTier} onChange={e => setSlaTier(e.target.value)}>
                                    <option value="GOLD">Gold (Unlimited)</option>
                                    <option value="SILVER">Silver (10k/day)</option>
                                    <option value="BRONZE">Bronze (1k/day)</option>
                                    <option value="FREE">Free (5 req/min)</option>
                                </select>
                            </div>

                            <button type="submit" className="primary" disabled={!selectedApi || !selectedClient}>Subscribe</button>
                        </form>
                    </div>
                </div>

                {/* RIGHT COLUMN: Marketplace & Subscriptions List */}
                <div style={{ display: 'flex', flexDirection: 'column', gap: '2rem' }}>

                    {/* MARKETPLACE */}
                    <div className="card">
                        <h2>API Marketplace</h2>
                        <div className="grid" style={{ gridTemplateColumns: '1fr' }}>
                            {apis.map(api => (
                                <div key={api.id} className="card" style={{ background: 'rgba(59, 130, 246, 0.1)', borderColor: selectedApi === api.id ? '#3b82f6' : 'rgba(59, 130, 246, 0.3)' }}>
                                    <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
                                        <div>
                                            <h3 style={{ margin: 0 }}>{api.name}</h3>
                                            <p style={{ margin: '0.2rem 0', fontSize: '0.9em', color: '#94a3b8' }}>{api.contextPath} • v{api.version}</p>
                                        </div>
                                        <button
                                            className={selectedApi === api.id ? 'primary' : ''}
                                            onClick={() => setSelectedApi(api.id)}
                                        >
                                            {selectedApi === api.id ? 'Selected' : 'Select'}
                                        </button>
                                    </div>
                                </div>
                            ))}
                            {apis.length === 0 && <p>No APIs available.</p>}
                        </div>
                    </div>

                    {/* SUBSCRIPTIONS LIST */}
                    <div className="card">
                        <h2>Active Subscriptions</h2>
                        <table style={{ width: '100%', borderCollapse: 'collapse' }}>
                            <thead>
                                <tr style={{ textAlign: 'left', borderBottom: '1px solid #334155' }}>
                                    <th style={{ padding: '0.5rem' }}>App</th>
                                    <th style={{ padding: '0.5rem' }}>API</th>
                                    <th style={{ padding: '0.5rem' }}>Tier</th>
                                </tr>
                            </thead>
                            <tbody>
                                {subscriptions.map(sub => {
                                    const clientName = clients.find(c => c.clientId === sub.clientId)?.name || sub.clientId
                                    const apiName = apis.find(a => a.id === sub.apiId)?.name || sub.apiId
                                    return (
                                        <tr key={sub.id} style={{ borderBottom: '1px solid rgba(255,255,255,0.05)' }}>
                                            <td style={{ padding: '0.5rem' }}>{clientName}</td>
                                            <td style={{ padding: '0.5rem' }}>{apiName}</td>
                                            <td style={{ padding: '0.5rem' }}><span className="badge">{sub.slaTier}</span></td>
                                        </tr>
                                    )
                                })}
                                {subscriptions.length === 0 && <tr><td colSpan="3" style={{ padding: '1rem', color: '#64748b' }}>No active subscriptions.</td></tr>}
                            </tbody>
                        </table>
                    </div>
                </div>
            </div>
        </div>
    )
}
