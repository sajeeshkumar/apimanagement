import { useState } from 'react'
import { BrowserRouter as Router, Routes, Route, Link, useLocation } from 'react-router-dom'
import AdminPortal from './components/AdminPortal'
import ClientPortal from './components/ClientPortal'

function Nav() {
  const location = useLocation();
  
  return (
    <nav className="nav">
      <Link to="/" className={location.pathname === '/' ? 'active' : ''}>Home</Link>
      <Link to="/admin" className={location.pathname === '/admin' ? 'active' : ''}>Admin Portal</Link>
      <Link to="/client" className={location.pathname === '/client' ? 'active' : ''}>Client Portal</Link>
    </nav>
  )
}

function Home() {
  return (
    <div className="container" style={{textAlign: 'center', marginTop: '4rem'}}>
      <h1>API Control Plane</h1>
      <p style={{fontSize: '1.2em', color: '#94a3b8', maxWidth: '600px', margin: '0 auto'}}>
        Manage your APIs and subscriptions with ease. Select a portal to get started.
      </p>
      
      <div className="grid" style={{marginTop: '3rem', maxWidth: '800px', margin: '3rem auto'}}>
        <Link to="/admin" style={{textDecoration: 'none'}}>
          <div className="card" style={{height: '100%', display: 'flex', flexDirection: 'column', alignItems: 'center'}}>
            <h2>Admin Portal</h2>
            <p>Publish APIs, manage consumers, and oversee the platform.</p>
            <button className="primary" style={{marginTop: 'auto'}}>Enter Admin</button>
          </div>
        </Link>
        <Link to="/client" style={{textDecoration: 'none'}}>
          <div className="card" style={{height: '100%', display: 'flex', flexDirection: 'column', alignItems: 'center'}}>
            <h2>Client Portal</h2>
            <p>Discover APIs, register applications, and subscribe to services.</p>
            <button className="primary" style={{marginTop: 'auto'}}>Enter Client</button>
          </div>
        </Link>
      </div>
    </div>
  )
}

function App() {
  return (
    <Router>
      <Nav />
      <Routes>
        <Route path="/" element={<Home />} />
        <Route path="/admin" element={<AdminPortal />} />
        <Route path="/client" element={<ClientPortal />} />
      </Routes>
    </Router>
  )
}

export default App
