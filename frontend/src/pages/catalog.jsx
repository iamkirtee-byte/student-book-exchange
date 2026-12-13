import { useEffect, useState } from 'react'
import { Link, useNavigate, useParams } from 'react-router-dom'
import { api, getErrorMessage } from '../api'
import { useAuth } from '../AuthContext'
import { BookGrid, Loading, Notice, PageHeading } from '../components'

export function ExplorePage() {
  const [filters, setFilters] = useState({ q: '', type: '', condition: '' })
  const [applied, setApplied] = useState(filters)
  const [result, setResult] = useState({ content: [], page: 0, totalPages: 0, totalElements: 0 })
  const [busy, setBusy] = useState(true)
  const [error, setError] = useState('')
  const [page, setPage] = useState(0)
  useEffect(() => {
    let alive = true; setBusy(true); setError('')
    api.get('/books', { params: { ...applied, page, size: 12 } })
      .then(({ data }) => alive && setResult(data))
      .catch((reason) => alive && setError(getErrorMessage(reason)))
      .finally(() => alive && setBusy(false))
    return () => { alive = false }
  }, [applied, page])
  function submit(event) { event.preventDefault(); setPage(0); setApplied(filters) }
  return <section className="wrap page-section">
    <PageHeading eyebrow="THE CAMPUS SHELF" title="Find a good next chapter." description="Search real listings shared by students. Every book has somewhere to go." action={<span className="result-count">{result.totalElements} books in the exchange</span>} />
    <form className="filter-bar" onSubmit={submit}>
      <label className="search-input"><span>⌕</span><input aria-label="Search books" placeholder="Title, author, or subject" value={filters.q} onChange={(e) => setFilters({ ...filters, q: e.target.value })}/></label>
      <select aria-label="Listing type" value={filters.type} onChange={(e) => setFilters({ ...filters, type: e.target.value })}><option value="">Any way to share</option><option value="EXCHANGE">Exchange</option><option value="DONATION">Donation</option><option value="BORROW">Borrow</option></select>
      <select aria-label="Book condition" value={filters.condition} onChange={(e) => setFilters({ ...filters, condition: e.target.value })}><option value="">Any condition</option><option value="NEW">New</option><option value="LIKE_NEW">Like new</option><option value="GOOD">Good</option><option value="FAIR">Fair</option></select>
      <button className="button button-dark">Search <span>↗</span></button>
    </form>
    <Notice kind="error">{error}</Notice>
    {busy ? <Loading label="Finding your next book…"/> : result.content.length ? <BookGrid books={result.content}/> : <div className="empty-state"><span className="empty-icon">✳</span><h3>No books on this shelf yet</h3><p>Try another search, or be the first student to list a book.</p><Link className="button button-outline" to="/app/listings/new">List a book <span>↗</span></Link></div>}
    {result.totalPages > 1 && <div className="pagination"><button disabled={page === 0} onClick={() => setPage(page - 1)}>← Previous</button><span>Page {page + 1} of {result.totalPages}</span><button disabled={page + 1 >= result.totalPages} onClick={() => setPage(page + 1)}>Next →</button></div>}
  </section>
}

export function BookDetailPage() {
  const { id } = useParams()
  const { user } = useAuth()
  const navigate = useNavigate()
  const [book, setBook] = useState(null)
  const [ownBooks, setOwnBooks] = useState([])
  const [offeredBookId, setOfferedBookId] = useState('')
  const [dueDate, setDueDate] = useState('')
  const [error, setError] = useState('')
  const [message, setMessage] = useState('')
  const [busy, setBusy] = useState(true)
  useEffect(() => {
    api.get(`/books/${id}`).then(({ data }) => setBook(data)).catch((reason) => setError(getErrorMessage(reason))).finally(() => setBusy(false))
  }, [id])
  useEffect(() => {
    if (user) api.get('/books/my-listings').then(({ data }) => setOwnBooks(data.filter((item) => item.status === 'AVAILABLE' && item.listingType === 'EXCHANGE'))).catch(() => {})
  }, [user])
  async function requestBook() {
    setError(''); setMessage('')
    try {
      const payload = { requestType: book.listingType }
      if (book.listingType === 'EXCHANGE') payload.offeredBookId = Number(offeredBookId)
      if (book.listingType === 'BORROW') payload.expectedReturnDate = dueDate
      await api.post(`/requests/books/${book.id}`, payload)
      setMessage('Request sent. We’ll let you know when the owner responds.')
    } catch (reason) { setError(getErrorMessage(reason)) }
  }
  if (busy) return <section className="wrap page-section"><Loading/></section>
  if (!book) return <section className="wrap page-section"><Notice kind="error">{error || 'This listing is no longer available.'}</Notice><Link to="/explore">← Back to the shelf</Link></section>
  const isOwner = user?.id === book.ownerId
  return <section className="wrap page-section detail-section">
    <Link className="back-link" to="/explore">← Back to the shelf</Link>
    <div className="detail-grid"><div className={`detail-art book-art art-${book.id % 5}`}><span className="art-kicker">{book.subject}</span><span className="book-spine"/><span className="art-title">{book.title}</span><span className="art-author">{book.author}</span><span className="art-stamp">M.</span></div>
      <div className="detail-copy"><p className="eyebrow">{book.listingType} · {book.condition?.replace('_', ' ')}</p><h1>{book.title}</h1><p className="detail-byline">by {book.author}{book.edition && ` · ${book.edition}`}</p><div className="detail-rule"/><p>{book.description || 'A book shared by a student in your campus community. Ask the owner for any details you need.'}</p><div className="owner-note"><span className="owner-avatar">{book.ownerName?.slice(0,1)}</span><div><small>SHARED BY</small><strong>{book.ownerName}</strong></div></div>
        <Notice kind="error">{error}</Notice><Notice kind="success">{message}</Notice>
        {!user ? <Link className="button button-dark" to="/login">Log in to request this book <span>↗</span></Link> : isOwner ? <Link className="button button-outline" to="/app/listings">Manage your listing <span>↗</span></Link> : <div className="request-box">
          {book.listingType === 'EXCHANGE' && <label>Your exchange offer<select value={offeredBookId} onChange={(e) => setOfferedBookId(e.target.value)}><option value="">Choose one of your exchange books</option>{ownBooks.map((item) => <option key={item.id} value={item.id}>{item.title}</option>)}</select></label>}
          {book.listingType === 'BORROW' && <label>Expected return date<input type="date" min={new Date().toISOString().slice(0, 10)} max={new Date(Date.now() + 90 * 86400000).toISOString().slice(0, 10)} value={dueDate} onChange={(e) => setDueDate(e.target.value)}/></label>}
          <button className="button button-dark" onClick={requestBook} disabled={(book.listingType === 'EXCHANGE' && !offeredBookId) || (book.listingType === 'BORROW' && !dueDate)}>Request to {book.listingType.toLowerCase()} <span>↗</span></button>
        </div>}
        <small className="microcopy">Your request is sent to the book owner. Sharing details stay between students.</small>
      </div>
    </div>
  </section>
}
