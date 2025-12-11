import React, { useState, useEffect } from 'react';

const OwnerSearchResults = ({ lastName = '', apiBaseUrl = '/api/owners' }) => {
  const [owners, setOwners] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);
  const [currentPage, setCurrentPage] = useState(1);
  const [totalPages, setTotalPages] = useState(0);
  const [totalItems, setTotalItems] = useState(0);

  useEffect(() => {
    const fetchOwners = async () => {
      setLoading(true);
      setError(null);

      try {
        const params = new URLSearchParams({
          lastName: lastName,
          page: currentPage.toString()
        });

        const response = await fetch(`${apiBaseUrl}?${params}`);

        if (!response.ok) {
          throw new Error(`HTTP error! status: ${response.status}`);
        }

        const data = await response.json();

        setOwners(data.owners || []);
        setTotalPages(data.totalPages || 0);
        setTotalItems(data.totalItems || 0);
      } catch (err) {
        setError(err.message);
        setOwners([]);
      } finally {
        setLoading(false);
      }
    };

    fetchOwners();
  }, [lastName, currentPage, apiBaseUrl]);

  const handlePageChange = (newPage) => {
    if (newPage >= 1 && newPage <= totalPages) {
      setCurrentPage(newPage);
    }
  };

  if (loading) {
    return (
      <div className="d-flex justify-content-center p-4" data-testid="loading-spinner">
        <div className="spinner-border text-primary" role="status">
          <span className="visually-hidden">Loading...</span>
        </div>
      </div>
    );
  }

  if (error) {
    return (
      <div className="alert alert-danger" role="alert" data-testid="error-message">
        Error loading owners: {error}
      </div>
    );
  }

  if (owners.length === 0) {
    return (
      <div className="alert alert-info" role="alert" data-testid="empty-state">
        <h4 className="alert-heading">No Customers Found</h4>
        <p className="mb-0">
          No owners match your search criteria. Please try a different search term.
        </p>
      </div>
    );
  }

  return (
    <div className="owner-search-results" data-testid="owner-results">
      <div className="table-responsive">
        <table className="table table-striped table-hover">
          <thead className="table-dark">
            <tr>
              <th scope="col">Name</th>
              <th scope="col">Address</th>
              <th scope="col">City</th>
              <th scope="col">Telephone</th>
            </tr>
          </thead>
          <tbody>
            {owners.map((owner) => (
              <tr key={owner.publicId} data-testid="owner-row">
                <td>{owner.firstName} {owner.lastName}</td>
                <td>{owner.address}</td>
                <td>{owner.city}</td>
                <td>{owner.telephone}</td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>

      {totalPages > 1 && (
        <nav aria-label="Owner search results pagination" data-testid="pagination">
          <div className="d-flex justify-content-between align-items-center">
            <span className="text-muted">
              Showing page {currentPage} of {totalPages} ({totalItems} total owners)
            </span>
            <ul className="pagination mb-0">
              <li className={`page-item ${currentPage === 1 ? 'disabled' : ''}`}>
                <button
                  className="page-link"
                  onClick={() => handlePageChange(currentPage - 1)}
                  disabled={currentPage === 1}
                  aria-label="Previous page"
                >
                  Previous
                </button>
              </li>
              {Array.from({ length: totalPages }, (_, i) => i + 1).map((page) => (
                <li key={page} className={`page-item ${page === currentPage ? 'active' : ''}`}>
                  <button
                    className="page-link"
                    onClick={() => handlePageChange(page)}
                    aria-label={`Page ${page}`}
                    aria-current={page === currentPage ? 'page' : undefined}
                  >
                    {page}
                  </button>
                </li>
              ))}
              <li className={`page-item ${currentPage === totalPages ? 'disabled' : ''}`}>
                <button
                  className="page-link"
                  onClick={() => handlePageChange(currentPage + 1)}
                  disabled={currentPage === totalPages}
                  aria-label="Next page"
                >
                  Next
                </button>
              </li>
            </ul>
          </div>
        </nav>
      )}
    </div>
  );
};

export default OwnerSearchResults;
