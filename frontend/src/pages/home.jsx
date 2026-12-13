import { useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import { api, getErrorMessage } from '../api'
import { BookGrid, Notice } from '../components'
import { useAuth } from '../AuthContext'

export function HomePage() {
  const { user } = useAuth()
  const [books, setBooks] = useState([])
  const [error, setError] = useState('')
  useEffect(() => {
    api.get('/books', { params: { page: 0, size: 3 } }).then(({ data }) => setBooks(data.content))
      .catch((reason) => setError(getErrorMessage(reason)))
  }, [])

  return <div className="home-page">
    <section className="hero wrap">
      <div className="hero-copy"><div className="eyebrow-line"><span className="line"/> CAMPUS BOOKS, CIRCULATING</div>
        <h1>Pass a good book<br/><em>forward.</em></h1>
        <p className="hero-text">A little less spend. A lot more sharing. Find the books your next semester needs, or give your old favourites a new chapter.</p>
        <div className="hero-actions"><Link className="button button-dark" to="/explore">Find your next read <span>↗</span></Link><Link className="button button-light" to={user ? '/app/listings/new' : '/register'}>Share a book</Link></div>
        <div className="hero-note"><span className="avatar-stack"><b>R</b><b>A</b><b>S</b></span><span>Made for students.<br/><strong>Kept in circulation.</strong></span></div>
      </div>
      <div className="hero-visual" aria-label="Illustrated stack of academic books">
        <div className="sun-disc"/><div className="circle-label">READ · SHARE · REPEAT</div>
        <div className="hero-book hero-book-back"><span>INTRODUCTION TO</span><b>ALGORITHMS</b><small>THIRD EDITION</small></div>
        <div className="hero-book hero-book-front"><span>THE ART OF</span><b>COMPUTER<br/>SCIENCE</b><small>NOTES FROM THE STACK</small></div>
        <div className="hero-doodle">✳</div><div className="hero-caption">A second life<br/>for good ideas.</div>
      </div>
    </section>
    <section className="values-strip"><div className="wrap values-inner"><span>01 / Affordable learning</span><span>02 / Student-to-student</span><span>03 / Reuse what we have</span><span>SDG 4 · QUALITY EDUCATION</span></div></section>
    <section className="wrap featured-section"><div className="section-title"><div><p className="eyebrow">THE COMMUNITY SHELF</p><h2>Books looking for<br/>their next desk.</h2></div><Link to="/explore">Browse the shelf <span>↗</span></Link></div>
      <Notice kind="error">{error}</Notice><BookGrid books={books}/>{!error && books.length === 0 && <p className="muted">There are no available listings yet. Be the first to add one.</p>}
      <div className="center-action"><Link className="button button-outline" to="/explore">See all available books <span>↗</span></Link></div>
    </section>
    <section className="share-band"><div className="wrap share-inner"><div><p className="eyebrow">YOUR SHELF HAS A STORY</p><h2>Finished with a book?<br/><em>Keep it moving.</em></h2></div><Link className="button button-cream" to={user ? '/app/listings/new' : '/register'}>List a book in a minute <span>↗</span></Link></div></section>
  </div>
}
