import { useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import { api, getErrorMessage } from '../api'
import { useAuth } from '../AuthContext'
import { EmptyState, Loading, Notice, PageHeading, RequestStatus } from '../components'

export function RequestsPage() {
  const { user } = useAuth()
  const [requests, setRequests] = useState(null)
  const [filter, setFilter] = useState('ALL')
  const [error, setError] = useState('')
  async function load() {
    try { const { data } = await api.get('/requests'); setRequests(data); setError('') }
    catch (reason) { setError(getErrorMessage(reason)); setRequests([]) }
  }
  useEffect(() => { load() }, [])
  async function act(id, action) {
    try { await api.put(`/requests/${id}/${action}`); await load() }
    catch (reason) { setError(getErrorMessage(reason)) }
  }
  const shown = (requests || []).filter((item) => filter === 'ALL' || (filter === 'INCOMING' ? item.ownerId === user?.id : item.requesterId === user?.id))
  return <section className="wrap page-section">
    <PageHeading eyebrow="THE HANDOFF" title="Requests & returns." description="Every good book has a next reader. Keep the handoff moving."/>
    <div className="tabs" role="tablist"><button className={filter === 'ALL' ? 'selected' : ''} onClick={() => setFilter('ALL')}>All activity</button><button className={filter === 'INCOMING' ? 'selected' : ''} onClick={() => setFilter('INCOMING')}>To me</button><button className={filter === 'OUTGOING' ? 'selected' : ''} onClick={() => setFilter('OUTGOING')}>From me</button></div>
    <Notice kind="error">{error}</Notice>
    {requests === null ? <Loading label="Checking your requests…"/> : shown.length ? <div className="request-list">{shown.map((item) => {
      const incoming = item.ownerId === user?.id
      const canManage = incoming || user?.role === 'ADMIN'
      return <article className="request-row" key={item.id}><div className="request-symbol">{item.requestType === 'BORROW' ? '◷' : item.requestType === 'EXCHANGE' ? '⇄' : '↗'}</div><div className="request-copy"><div className="request-title"><span className="eyebrow">{incoming ? 'INCOMING' : 'OUTGOING'} · {item.requestType}</span><RequestStatus status={item.status}/></div><h3>{incoming ? <>{item.requesterName} wants <strong>{item.bookTitle}</strong></> : <>You requested <strong>{item.bookTitle}</strong></>}</h3>
        <p>{item.requestType === 'BORROW' && item.expectedReturnDate ? `Expected return ${item.expectedReturnDate} · ` : ''}{item.offeredBookTitle && `Offered: ${item.offeredBookTitle} · `}{new Date(item.createdAt).toLocaleDateString()}</p></div>
        <div className="request-actions">{canManage && item.status === 'PENDING' && <><button className="button button-outline button-small" onClick={() => act(item.id, 'reject')}>Decline</button><button className="button button-dark button-small" onClick={() => act(item.id, 'approve')}>Accept</button></>}{!incoming && item.requestType === 'BORROW' && item.status === 'APPROVED' && <button className="button button-dark button-small" onClick={() => act(item.id, 'return')}>Mark returned</button>}</div>
      </article>
    })}</div> : <EmptyState title="No requests here yet" action={<Link className="button button-outline" to="/explore">Explore the shelf <span>↗</span></Link>}>Requests from and to you will appear here when a student wants to share a book.</EmptyState>}
  </section>
}

export function NotificationsPage() {
  const [notifications, setNotifications] = useState(null)
  const [error, setError] = useState('')
  async function load() {
    try { const { data } = await api.get('/notifications'); setNotifications(data); setError('') }
    catch (reason) { setError(getErrorMessage(reason)); setNotifications([]) }
  }
  useEffect(() => { load() }, [])
  async function markRead(id) {
    try { await api.put(`/notifications/${id}/read`); await load() }
    catch (reason) { setError(getErrorMessage(reason)) }
  }
  return <section className="wrap page-section">
    <PageHeading eyebrow="A NOTE FROM THE SHELF" title="Notifications." description="Updates on requests and books finding their next home."/>
    <Notice kind="error">{error}</Notice>
    {notifications === null ? <Loading/> : notifications.length ? <div className="notification-list">{notifications.map((note) => <article className={`notification-row ${note.read ? 'is-read' : ''}`} key={note.id}><span className="notification-dot"/><div><p>{note.message}</p><small>{new Date(note.createdAt).toLocaleString()}</small></div>{!note.read && <button className="text-button" onClick={() => markRead(note.id)}>Mark read</button>}</article>)}</div> : <EmptyState title="All quiet for now" action={<Link className="button button-outline" to="/explore">Explore books <span>↗</span></Link>}>When a student requests your book or replies to a request, you’ll see it here.</EmptyState>}
  </section>
}
