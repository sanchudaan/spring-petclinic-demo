import React from 'react';
import { render, screen, waitFor } from '@testing-library/react';
import OwnerSearchResults from './OwnerSearchResults';

const mockOwnersResponse = {
  owners: [
    {
      publicId: 'b3duZXItMQ',
      firstName: 'George',
      lastName: 'Franklin',
      address: '110 W. Liberty St.',
      city: 'Madison',
      telephone: '6085551023'
    },
    {
      publicId: 'b3duZXItMg',
      firstName: 'Betty',
      lastName: 'Davis',
      address: '638 Cardinal Ave.',
      city: 'Sun Prairie',
      telephone: '6085551749'
    }
  ],
  currentPage: 1,
  totalPages: 1,
  totalItems: 2
};

const mockEmptyResponse = {
  owners: [],
  currentPage: 1,
  totalPages: 0,
  totalItems: 0
};

const mockPaginatedResponse = {
  owners: [
    {
      publicId: 'b3duZXItMQ',
      firstName: 'George',
      lastName: 'Franklin',
      address: '110 W. Liberty St.',
      city: 'Madison',
      telephone: '6085551023'
    }
  ],
  currentPage: 1,
  totalPages: 3,
  totalItems: 15
};

describe('OwnerSearchResults', () => {
  beforeEach(() => {
    global.fetch = jest.fn();
  });

  afterEach(() => {
    jest.resetAllMocks();
  });

  it('displays loading spinner while fetching data', async () => {
    global.fetch.mockImplementation(() => new Promise(() => {}));

    render(<OwnerSearchResults />);

    expect(screen.getByTestId('loading-spinner')).toBeInTheDocument();
  });

  it('displays owners in a data table when data is loaded', async () => {
    global.fetch.mockResolvedValueOnce({
      ok: true,
      json: () => Promise.resolve(mockOwnersResponse)
    });

    render(<OwnerSearchResults />);

    await waitFor(() => {
      expect(screen.getByTestId('owner-results')).toBeInTheDocument();
    });

    expect(screen.getByText('George Franklin')).toBeInTheDocument();
    expect(screen.getByText('Betty Davis')).toBeInTheDocument();
    expect(screen.getByText('110 W. Liberty St.')).toBeInTheDocument();
    expect(screen.getByText('Madison')).toBeInTheDocument();
    expect(screen.getByText('6085551023')).toBeInTheDocument();
  });

  it('displays "No Customers Found" when no owners match search', async () => {
    global.fetch.mockResolvedValueOnce({
      ok: true,
      json: () => Promise.resolve(mockEmptyResponse)
    });

    render(<OwnerSearchResults lastName="Unknown" />);

    await waitFor(() => {
      expect(screen.getByTestId('empty-state')).toBeInTheDocument();
    });

    expect(screen.getByText('No Customers Found')).toBeInTheDocument();
    expect(screen.getByText(/No owners match your search criteria/)).toBeInTheDocument();
  });

  it('displays error message when API call fails', async () => {
    global.fetch.mockResolvedValueOnce({
      ok: false,
      status: 500
    });

    render(<OwnerSearchResults />);

    await waitFor(() => {
      expect(screen.getByTestId('error-message')).toBeInTheDocument();
    });

    expect(screen.getByText(/Error loading owners/)).toBeInTheDocument();
  });

  it('calls API with correct lastName parameter', async () => {
    global.fetch.mockResolvedValueOnce({
      ok: true,
      json: () => Promise.resolve(mockOwnersResponse)
    });

    render(<OwnerSearchResults lastName="Franklin" />);

    await waitFor(() => {
      expect(global.fetch).toHaveBeenCalledWith(
        expect.stringContaining('lastName=Franklin')
      );
    });
  });

  it('displays pagination when multiple pages exist', async () => {
    global.fetch.mockResolvedValueOnce({
      ok: true,
      json: () => Promise.resolve(mockPaginatedResponse)
    });

    render(<OwnerSearchResults />);

    await waitFor(() => {
      expect(screen.getByTestId('pagination')).toBeInTheDocument();
    });

    expect(screen.getByText(/Showing page 1 of 3/)).toBeInTheDocument();
    expect(screen.getByLabelText('Previous page')).toBeDisabled();
    expect(screen.getByLabelText('Next page')).not.toBeDisabled();
  });

  it('does not display pagination when only one page exists', async () => {
    global.fetch.mockResolvedValueOnce({
      ok: true,
      json: () => Promise.resolve(mockOwnersResponse)
    });

    render(<OwnerSearchResults />);

    await waitFor(() => {
      expect(screen.getByTestId('owner-results')).toBeInTheDocument();
    });

    expect(screen.queryByTestId('pagination')).not.toBeInTheDocument();
  });

  it('renders responsive table with correct headers', async () => {
    global.fetch.mockResolvedValueOnce({
      ok: true,
      json: () => Promise.resolve(mockOwnersResponse)
    });

    render(<OwnerSearchResults />);

    await waitFor(() => {
      expect(screen.getByTestId('owner-results')).toBeInTheDocument();
    });

    expect(screen.getByText('Name')).toBeInTheDocument();
    expect(screen.getByText('Address')).toBeInTheDocument();
    expect(screen.getByText('City')).toBeInTheDocument();
    expect(screen.getByText('Telephone')).toBeInTheDocument();
  });

  it('renders correct number of owner rows', async () => {
    global.fetch.mockResolvedValueOnce({
      ok: true,
      json: () => Promise.resolve(mockOwnersResponse)
    });

    render(<OwnerSearchResults />);

    await waitFor(() => {
      expect(screen.getByTestId('owner-results')).toBeInTheDocument();
    });

    const ownerRows = screen.getAllByTestId('owner-row');
    expect(ownerRows).toHaveLength(2);
  });
});
