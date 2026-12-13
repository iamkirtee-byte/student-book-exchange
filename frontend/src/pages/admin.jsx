import { useEffect, useState } from 'react'
import { api, getErrorMessage } from '../api'
import { EmptyState, Loading, Notice, PageHeading, RequestStatus, StatCard } from '../components'

export function AdminPage() {
  const [dashboard, setDashboard] = useState(null)
  const [users, setUsers] = useState([])
  const [books, setBooks] = useState([])
  const [requests, setRequests] = useState([])
  const [error, setError] = useState('')
  const [tab, setTab] = useState('BOOKS')
  async function load() {
    try {
      const [stats, userList, bookList, requestList] = await Promise.all([
        api.get('/admin/dashboard'), api.get('/admin/users'), api.get('/admin/books'), api.get('/admin/requests'),
      ])
      setDashboard(stats.data); setUsers(userList.data); setBooks(bookList.data); setRequests(requestList.data); setError('')
    } catch (reason) { setError(getErrorMessage(reason)) }
  }
  useEffect(() => { load() }, [])
  async function remove(id) {
    try { await api.delete(`/admin/books/${id}`); await load() }
    catch (reason) { setError(getErrorMessage(reason)) }
  }
  async function respond(id, action) {
    try { await api.put(`/requests/${id}/${action}`); await load() }
    catch (reason) { setError(getErrorMessage(reason)) }
  }
  return <section className="wrap page-section">
    <PageHeading eyebrow="KEEP THE SHELF HEALTHY" title="Admin overview." description="A live view of the books, students, and requests in the exchange."/>
    <Notice kind="error">{error}</Notice>
    {!dashboard ? <Loading label="Loading platform overview…"/> : <>
      <div className="stats-grid admin-stats"><StatCard label="Students" value={dashboard.students} note="Registered accounts" icon="♧"/><StatCard label="Books" value={dashboard.books} note="All current listings" icon="▤"/><StatCard label="Open requests" value={dashboard.openRequests} note="Waiting on a response" icon="↘"/>{Object.entries(dashboard.booksByStatus || {}).map(([status, count]) => <StatCard key={status} label={status.toLowerCase()} value={count} note="Book status" icon="✳"/>)}</div>
      <div className="tabs"><button className={tab === 'BOOKS' ? 'selected' : ''} onClick={() => setTab('BOOKS')}>Book listings</button><button className={tab === 'REQUESTS' ? 'selected' : ''} onClick={() => setTab('REQUESTS')}>Requests & history</button><button className={tab === 'USERS' ? 'selected' : ''} onClick={() => setTab('USERS')}>Students</button></div>
      {tab === 'BOOKS' ? books.length ? <div className="table-wrap"><table><thead><tr><th>BOOK</th><th>OWNER</th><th>TYPE</th><th>STATUS</th><th></th></tr></thead><tbody>{books.map((book) => <tr key={book.id}><td><strong>{book.title}</strong><small>{book.author} · {book.subject}</small></td><td>{book.ownerName}</td><td>{book.listingType}</td><td><RequestStatus status={book.status}/></td><td>{book.status !== 'REMOVED' && book.status !== 'BORROWED' && <button className="text-button danger-text" onClick={() => remove(book.id)}>Remove</button>}</td></tr>)}</tbody></table></div> : <EmptyState title="No listings yet">Student book listings will appear here.</EmptyState>
        : tab === 'REQUESTS' ? requests.length ? <div className="table-wrap"><table><thead><tr><th>BOOK</th><th>FROM</th><th>OWNER</th><th>TYPE</th><th>STATUS</th><th></th></tr></thead><tbody>{requests.map((request) => <tr key={request.id}><td><strong>{request.bookTitle}</strong><small>Request #{request.id}</small></td><td>{request.requesterName}</td><td>{request.ownerName}</td><td>{request.requestType}</td><td><RequestStatus status={request.status}/></td><td>{request.status === 'PENDING' && <div className="table-actions"><button className="text-button danger-text" onClick={() => respond(request.id, 'reject')}>Decline</button><button className="text-button" onClick={() => respond(request.id, 'approve')}>Accept</button></div>}</td></tr>)}</tbody></table></div> : <EmptyState title="No requests yet">Exchange, donation, and borrow history will appear here.</EmptyState>
          : users.length ? <div className="table-wrap"><table><thead><tr><th>STUDENT</th><th>EMAIL</th><th>JOINED</th></tr></thead><tbody>{users.map((student) => <tr key={student.id}><td><strong>{student.name}</strong><small>Student #{student.id}</small></td><td>{student.email}</td><td>{new Date(student.createdAt).toLocaleDateString()}</td></tr>)}</tbody></table></div> : <EmptyState title="No student accounts yet">Accounts will appear here after registration.</EmptyState>}
    </>}
  </section>
}
