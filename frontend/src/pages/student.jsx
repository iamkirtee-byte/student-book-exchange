import { useEffect, useState } from 'react'
import { Link, useNavigate, useParams } from 'react-router-dom'
import { api, getErrorMessage } from '../api'
import { useAuth } from '../AuthContext'
import { BookGrid, EmptyState, Loading, Notice, PageHeading, SectionTitle, StatCard } from '../components'

export function DashboardPage() {
  const { user } = useAuth()
  const [data, setData] = useState(null)
  const [error, setError] = useState('')
  useEffect(() => { api.get('/dashboard').then(({ data: result }) => setData(result)).catch((reason) => setError(getErrorMessage(reason))) }, [])
  return <section className="wrap page-section">
    <PageHeading eyebrow="YOUR MARGIN" title={<>Good day, {user?.name?.split(' ')[0]}.</>} description="Here’s what’s moving on your campus shelf." action={<Link className="button button-dark" to="/app/listings/new">+ List a book</Link>} />
    <Notice kind="error">{error}</Notice>
    {!data ? <Loading label="Loading your dashboard…"/> : <>
      <div className="stats-grid"><StatCard label="Your listings" value={data.myListings} note="Books you’ve shared" icon="↗"/><StatCard label="Available" value={data.availableListings} note="Ready for a new desk" icon="✳"/><StatCard label="Requests to you" value={data.pendingRequests} note="Waiting for your reply" icon="↘"/><StatCard label="Borrowing" value={data.activeBorrowings} note="Books to return" icon="◷"/></div>
      <div className="dashboard-content"><div className="content-main"><SectionTitle title="Your latest listings" link="Manage all" to="/app/listings"/>{data.recentBooks.length ? <BookGrid books={data.recentBooks}/> : <EmptyState title="Your shelf is waiting" action={<Link className="button button-dark" to="/app/listings/new">Add your first book <span>↗</span></Link>}>List a book you’ve finished and help another student find it.</EmptyState>}</div>
        <aside className="side-note"><span className="side-spark">✳</span><p className="eyebrow">A SMALL REMINDER</p><h3>Sharing is a kind of scholarship.</h3><p>Every book passed on is one more student with a little more room to learn.</p><Link to="/explore">See what’s on the shelf <span>↗</span></Link></aside></div>
    </>}
  </section>
}

export function ListingsPage() {
  const [books, setBooks] = useState(null)
  const [error, setError] = useState('')
  async function load() {
    try { const { data } = await api.get('/books/my-listings'); setBooks(data); setError('') }
    catch (reason) { setError(getErrorMessage(reason)); setBooks([]) }
  }
  useEffect(() => { load() }, [])
  async function remove(id) {
    if (!window.confirm('Remove this listing from the campus shelf?')) return
    try { await api.delete(`/books/${id}`); await load() }
    catch (reason) { setError(getErrorMessage(reason)) }
  }
  return <section className="wrap page-section">
    <PageHeading eyebrow="YOUR BOOKS" title="Your campus shelf." description="Keep track of the books you’ve listed and where they are in their next chapter." action={<Link className="button button-dark" to="/app/listings/new">+ Add a book</Link>} />
    <Notice kind="error">{error}</Notice>
    {books === null ? <Loading/> : books.length ? <div className="listing-list">{books.map((book) => <article className="listing-row" key={book.id}><div className={`mini-art art-${book.id % 5}`}><span>{book.title.slice(0, 1)}</span></div><div className="listing-info"><span className="eyebrow">{book.listingType} · {book.status}</span><h3>{book.title}</h3><p>{book.author} · {book.condition?.replace('_', ' ')}</p></div><div className="listing-actions">{['AVAILABLE', 'TRANSFERRED'].includes(book.status) && <Link className="button button-outline button-small" to={`/app/listings/${book.id}/edit`}>{book.status === 'TRANSFERRED' ? 'Relist' : 'Edit'}</Link>}{book.status !== 'REMOVED' && book.status !== 'BORROWED' && <button className="text-button danger-text" onClick={() => remove(book.id)}>Remove</button>}</div></article>)}</div> : <EmptyState title="No listings yet" action={<Link className="button button-dark" to="/app/listings/new">List your first book <span>↗</span></Link>}>When you’re ready to pass a book on, it’ll show up here.</EmptyState>}
  </section>
}

const emptyBook = { title: '', author: '', subject: '', edition: '', description: '', condition: 'GOOD', listingType: 'BORROW' }

export function BookFormPage() {
  const { id } = useParams()
  const editing = Boolean(id)
  const navigate = useNavigate()
  const [form, setForm] = useState(emptyBook)
  const [error, setError] = useState('')
  const [busy, setBusy] = useState(false)
  useEffect(() => {
    if (editing) api.get('/books/my-listings').then(({ data }) => {
      const book = data.find((item) => String(item.id) === String(id))
      if (!book) throw new Error('This listing was not found in your books.')
      setForm({ title: book.title, author: book.author, subject: book.subject, edition: book.edition || '', description: book.description || '', condition: book.condition, listingType: book.listingType })
    }).catch((reason) => setError(getErrorMessage(reason)))
  }, [editing, id])
  function change(event) { setForm({ ...form, [event.target.name]: event.target.value }) }
  async function submit(event) {
    event.preventDefault(); setError(''); setBusy(true)
    try {
      if (editing) await api.put(`/books/${id}`, form)
      else await api.post('/books', form)
      navigate('/app/listings')
    } catch (reason) { setError(getErrorMessage(reason)) }
    finally { setBusy(false) }
  }
  return <section className="wrap page-section form-page">
    <Link className="back-link" to="/app/listings">← Back to your listings</Link>
    <PageHeading eyebrow="MAKE ROOM FOR A NEW READER" title={editing ? 'Edit your listing.' : 'Pass a book on.'} description="A few details help the right student find it."/>
    <form className="book-form" onSubmit={submit}>
      <Notice kind="error">{error}</Notice>
      <div className="form-grid"><label>Book title<input name="title" required maxLength="160" value={form.title} onChange={change} placeholder="e.g. Discrete Mathematics"/></label><label>Author<input name="author" required maxLength="120" value={form.author} onChange={change} placeholder="Author’s name"/></label><label>Subject<input name="subject" required maxLength="100" value={form.subject} onChange={change} placeholder="e.g. Computer Science"/></label><label>Edition <span className="optional">OPTIONAL</span><input name="edition" maxLength="40" value={form.edition} onChange={change} placeholder="e.g. 3rd edition"/></label>
        <label>Condition<select name="condition" value={form.condition} onChange={change}><option value="NEW">New</option><option value="LIKE_NEW">Like new</option><option value="GOOD">Good</option><option value="FAIR">Fair</option></select></label><label>How would you like to share it?<select name="listingType" value={form.listingType} onChange={change}><option value="BORROW">Lend it for a while</option><option value="EXCHANGE">Exchange for another book</option><option value="DONATION">Give it away</option></select></label></div>
      <label>Note for the next reader <span className="optional">OPTIONAL</span><textarea name="description" maxLength="800" rows="4" value={form.description} onChange={change} placeholder="Share a little about the book or its condition."/></label>
      <div className="form-actions"><button disabled={busy} className="button button-dark">{busy ? 'Saving…' : editing ? 'Save changes' : 'Add to the shelf'} <span>↗</span></button><Link className="text-button" to="/app/listings">Cancel</Link></div>
    </form>
  </section>
}
