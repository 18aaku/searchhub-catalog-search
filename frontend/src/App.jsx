import { useEffect, useRef, useState } from 'react';

const PAGE_SIZE = 20;
const DEBOUNCE_MS = 300;
const CATEGORIES = ['TOOLS', 'OFFICE', 'ELECTRONICS'];

function formatUsd(priceCents) {
  return new Intl.NumberFormat('en-US', {
    style: 'currency',
    currency: 'USD',
  }).format(priceCents / 100);
}

export default function App() {
  const [queryInput, setQueryInput] = useState('');
  const [debouncedQuery, setDebouncedQuery] = useState('');
  const [category, setCategory] = useState('');
  const [page, setPage] = useState(0);

  const [result, setResult] = useState({
    items: [],
    page: 0,
    size: PAGE_SIZE,
    total: 0,
    totalPages: 0,
  });
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');

  const requestSeqRef = useRef(0);

  useEffect(() => {
    const timer = setTimeout(() => {
      setDebouncedQuery((prev) => {
        if (prev !== queryInput) {
          setPage(0);
        }
        return queryInput;
      });
    }, DEBOUNCE_MS);
    return () => clearTimeout(timer);
  }, [queryInput]);

  useEffect(() => {
    const controller = new AbortController();
    const seq = ++requestSeqRef.current;

    const load = async () => {
      setLoading(true);
      setError('');
      try {
        const params = new URLSearchParams({
          page: String(page),
          size: String(PAGE_SIZE),
        });
        if (debouncedQuery.trim()) params.set('q', debouncedQuery);
        if (category) params.set('category', category);

        const res = await fetch(`/api/products/search?${params.toString()}`, {
          signal: controller.signal,
        });

        if (!res.ok) {
          let message = `Request failed (${res.status})`;
          try {
            const body = await res.json();
            if (body?.error) message = body.error;
          } catch {
            // keep default message
          }
          throw new Error(message);
        }

        const data = await res.json();
        if (seq === requestSeqRef.current) {
          setResult(data);
        }
      } catch (err) {
        if (err.name === 'AbortError') return;
        if (seq === requestSeqRef.current) {
          setError(err.message || 'Unable to load products.');
        }
      } finally {
        if (seq === requestSeqRef.current) {
          setLoading(false);
        }
      }
    };

    load();
    return () => controller.abort();
  }, [debouncedQuery, category, page]);

  const handleCategoryChange = (e) => {
    setCategory(e.target.value);
    setPage(0);
  };

  return (
    <main className="container py-4">
      <header className="mb-4">
        <h1 className="h3 mb-1">SearchHub Catalog</h1>
        <p className="text-muted mb-0">Prefix search across active inventory items.</p>
      </header>

      <section className="card shadow-sm mb-4">
        <div className="card-body">
          <div className="row g-3 align-items-end">
            <div className="col-md-7">
              <label htmlFor="search-q" className="form-label fw-semibold">
                Product name prefix
              </label>
              <input
                id="search-q"
                type="search"
                className="form-control"
                placeholder="e.g. alpha, A+B"
                maxLength={80}
                value={queryInput}
                onChange={(e) => setQueryInput(e.target.value)}
              />
            </div>

            <div className="col-md-5">
              <label htmlFor="search-category" className="form-label fw-semibold">
                Category
              </label>
              <select
                id="search-category"
                className="form-select"
                value={category}
                onChange={handleCategoryChange}
              >
                <option value="">All categories</option>
                {CATEGORIES.map((cat) => (
                  <option key={cat} value={cat}>{cat}</option>
                ))}
              </select>
            </div>
          </div>
        </div>
      </section>

      {error && (
        <div className="alert alert-danger" role="alert">
          {error}
        </div>
      )}

      <div className="d-flex justify-content-between align-items-center mb-2">
        <span className="text-muted small">
          {loading
            ? 'Searching...'
            : `${result.total} active product${result.total === 1 ? '' : 's'} found`}
        </span>
      </div>

      {!loading && !error && result.items.length === 0 ? (
        <div className="card shadow-sm">
          <div className="card-body text-center text-muted py-5">
            No active products match your search.
          </div>
        </div>
      ) : (
        <div className="card shadow-sm">
          <div className="table-responsive">
            <table className="table table-hover align-middle mb-0">
              <thead className="table-light">
                <tr>
                  <th scope="col">ID</th>
                  <th scope="col">Name</th>
                  <th scope="col">Category</th>
                  <th scope="col" className="text-end">Price</th>
                </tr>
              </thead>
              <tbody>
                {result.items.map((item) => (
                  <tr key={item.id}>
                    <td><code>{item.id}</code></td>
                    <td>{item.name}</td>
                    <td><span className="badge text-bg-secondary">{item.category}</span></td>
                    <td className="text-end">{formatUsd(item.priceCents)}</td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </div>
      )}

      <nav className="d-flex justify-content-between align-items-center mt-3" aria-label="Search results pagination">
        <button
          type="button"
          className="btn btn-outline-primary"
          disabled={loading || page === 0}
          onClick={() => setPage((p) => p - 1)}
        >
          Previous
        </button>
        <span className="small text-muted">
          Page {result.totalPages === 0 ? 0 : page + 1} of {result.totalPages}
        </span>
        <button
          type="button"
          className="btn btn-outline-primary"
          disabled={loading || page + 1 >= result.totalPages}
          onClick={() => setPage((p) => p + 1)}
        >
          Next
        </button>
      </nav>
    </main>
  );
}
