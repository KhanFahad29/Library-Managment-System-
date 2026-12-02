
import { useEffect, useState } from 'react'
import './App.css'

const API = 'https://library-managment-system-36nl.onrender.com/api'

const apiFetch = (url, options = {}) =>
    fetch(`${API}${url}`, { credentials: 'include', ...options })

function App() {
    const [currentUser, setCurrentUser] = useState(null)
    const [authLoading, setAuthLoading] = useState(true)
    const [serverSlow, setServerSlow] = useState(false)
    const [submitting, setSubmitting] = useState(false)
    const [showPassword, setShowPassword] = useState(false)
    const [authMessage, setAuthMessage] = useState('')
    const [loginEmail, setLoginEmail] = useState('')
    const [loginPassword, setLoginPassword] = useState('')
    const [showRegister, setShowRegister] = useState(false)

    const [registerName, setRegisterName] = useState('')
    const [registerEmail, setRegisterEmail] = useState('')
    const [registerPassword, setRegisterPassword] = useState('')
    const [registerPhone, setRegisterPhone] = useState('')

    const [books, setBooks] = useState([])
    const [members, setMembers] = useState([])
    const [loans, setLoans] = useState([])
    const [requests, setRequests] = useState([])

    const [loadingBooks, setLoadingBooks] = useState(false)
    const [loadingMembers, setLoadingMembers] = useState(false)
    const [loadingLoans, setLoadingLoans] = useState(false)
    const [loadingRequests, setLoadingRequests] = useState(false)

    const [bookMessage, setBookMessage] = useState('')
    const [memberMessage, setMemberMessage] = useState('')
    const [loanMessage, setLoanMessage] = useState('')
    const [requestMessage, setRequestMessage] = useState('')

    const [bookTitle, setBookTitle] = useState('')
    const [bookAuthor, setBookAuthor] = useState('')
    const [bookIsbn, setBookIsbn] = useState('')
    const [bookQuantity, setBookQuantity] = useState('')
    const [bookSearch, setBookSearch] = useState('')
    const [editingBookId, setEditingBookId] = useState(null)

    const [memberName, setMemberName] = useState('')
    const [memberEmail, setMemberEmail] = useState('')
    const [memberPhone, setMemberPhone] = useState('')
    const [registrationDate, setRegistrationDate] = useState(
        new Date().toISOString().split('T')[0]
    )
    const [memberSearch, setMemberSearch] = useState('')
    const [editingMemberId, setEditingMemberId] = useState(null)

    const [selectedBookId, setSelectedBookId] = useState('')
    const [selectedMemberId, setSelectedMemberId] = useState('')
    const [issueDate, setIssueDate] = useState(
        new Date().toISOString().split('T')[0]
    )
    const [dueDate, setDueDate] = useState('')
    const [requestingBookId, setRequestingBookId] = useState(null)
    const [approvalDueDates, setApprovalDueDates] = useState({})
    const [approvingRequestId, setApprovingRequestId] = useState(null)

    const [activeSection, setActiveSection] = useState('dashboard')
    const [sidebarOpen, setSidebarOpen] = useState(false)

    const isAdmin = currentUser?.role === 'ADMIN'
    const isStudent = currentUser?.role === 'STUDENT'

    const todayDate = (() => {
        const today = new Date()
        return [
            today.getFullYear(),
            String(today.getMonth() + 1).padStart(2, '0'),
            String(today.getDate()).padStart(2, '0')
        ].join('-')
    })()

    const tomorrowDate = (() => {
        const tomorrow = new Date()
        tomorrow.setDate(tomorrow.getDate() + 1)
        return [
            tomorrow.getFullYear(),
            String(tomorrow.getMonth() + 1).padStart(2, '0'),
            String(tomorrow.getDate()).padStart(2, '0')
        ].join('-')
    })()

    useEffect(() => {
        const timer = setTimeout(() => {
            setAuthLoading(false)
            setServerSlow(true)
        }, 3000)

        const checkSession = async () => {
            try {
                const response = await apiFetch('/auth/me')
                if (response.ok) setCurrentUser(await response.json())
            } catch {
                console.log('No active login session.')
            } finally {
                clearTimeout(timer)
                setAuthLoading(false)
                setServerSlow(false)
            }
        }

        checkSession()
        return () => clearTimeout(timer)
    }, [])

    const fetchBooks = async () => {
        setLoadingBooks(true)
        try {
            const response = await apiFetch('/books')
            if (!response.ok) throw new Error()
            setBooks(await response.json())
        } catch {
            setBookMessage('Unable to load books!')
        } finally {
            setLoadingBooks(false)
        }
    }

    const fetchMembers = async () => {
        if (currentUser?.role !== 'ADMIN') return
        setLoadingMembers(true)
        try {
            const response = await apiFetch('/members')
            if (!response.ok) throw new Error()
            setMembers(await response.json())
        } catch {
            setMemberMessage('Unable to load members!')
        } finally {
            setLoadingMembers(false)
        }
    }

    const fetchLoans = async () => {
        setLoadingLoans(true)
        try {
            const response = await apiFetch('/loans')
            if (!response.ok) throw new Error()
            setLoans(await response.json())
        } catch {
            setLoanMessage('Unable to load loans!')
        } finally {
            setLoadingLoans(false)
        }
    }

    const fetchRequests = async () => {
        if (!currentUser) return
        setLoadingRequests(true)
        try {
            const response = await apiFetch(
                isAdmin ? '/requests' : '/requests/my'
            )
            if (!response.ok) throw new Error()
            setRequests(await response.json())
        } catch {
            setRequestMessage('Unable to load book requests!')
        } finally {
            setLoadingRequests(false)
        }
    }

    useEffect(() => {
        if (!currentUser) return
        fetchBooks()
        fetchLoans()
        fetchRequests()
        if (currentUser.role === 'ADMIN') fetchMembers()
        else setMembers([])
    }, [currentUser])

    const handleLogin = async (event) => {
        event.preventDefault()
        setAuthMessage('')
        setSubmitting(true)
        try {
            const response = await apiFetch('/auth/login', {
                method: 'POST',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify({
                    email: loginEmail.trim(),
                    password: loginPassword
                })
            })

            if (!response.ok) {
                setAuthMessage('Invalid email or password!')
                return
            }

            setCurrentUser(await response.json())
            setLoginEmail('')
            setLoginPassword('')
        } catch {
            setAuthMessage('Unable to connect to backend.')
        } finally {
            setSubmitting(false)
        }
    }

    const handleRegister = async (event) => {
        event.preventDefault()
        setAuthMessage('')
        setSubmitting(true)
        try {
            const response = await apiFetch('/auth/register', {
                method: 'POST',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify({
                    name: registerName.trim(),
                    email: registerEmail.trim(),
                    password: registerPassword,
                    phone: registerPhone.trim()
                })
            })

            const result = await response.text()

            if (!response.ok) {
                setAuthMessage(result || 'Registration failed!')
                return
            }

            setAuthMessage('Registration successful! Please login.')
            setRegisterName('')
            setRegisterEmail('')
            setRegisterPassword('')
            setRegisterPhone('')
            setShowRegister(false)
        } catch {
            setAuthMessage('Unable to connect to backend.')
        } finally {
            setSubmitting(false)
        }
    }

    const handleLogout = async () => {
        try {
            await apiFetch('/auth/logout', { method: 'POST' })
        } catch {
            console.log('Logout request failed.')
        }

        setCurrentUser(null)
        setBooks([])
        setMembers([])
        setLoans([])
        setRequests([])
        setApprovalDueDates({})
        setActiveSection('dashboard')
    }

    const resetBookForm = () => {
        setBookTitle('')
        setBookAuthor('')
        setBookIsbn('')
        setBookQuantity('')
        setEditingBookId(null)
    }

    const handleBookSubmit = async (event) => {
        event.preventDefault()
        setBookMessage('')

        const bookData = {
            title: bookTitle.trim(),
            author: bookAuthor.trim(),
            isbn: bookIsbn.trim(),
            quantity: Number(bookQuantity)
        }

        try {
            const response = await apiFetch(
                editingBookId ? `/books/${editingBookId}` : '/books',
                {
                    method: editingBookId ? 'PUT' : 'POST',
                    headers: { 'Content-Type': 'application/json' },
                    body: JSON.stringify(bookData)
                }
            )

            const result = await response.text()

            if (!response.ok) {
                setBookMessage(result || 'Book operation failed.')
                return
            }

            setBookMessage(
                editingBookId
                    ? 'Book updated successfully!'
                    : 'Book added successfully!'
            )

            resetBookForm()
            await fetchBooks()
        } catch {
            setBookMessage('Unable to connect to backend.')
        }
    }

    const handleBookEdit = (book) => {
        setEditingBookId(book.id)
        setBookTitle(book.title)
        setBookAuthor(book.author)
        setBookIsbn(book.isbn || '')
        setBookQuantity(String(book.quantity))
        setActiveSection('add-book')
    }

    const handleBookDelete = async (id) => {
        if (!window.confirm('Are you sure you want to delete this book?')) return

        try {
            const response = await apiFetch(`/books/${id}`, {
                method: 'DELETE'
            })

            const result = await response.text()

            if (!response.ok) {
                setBookMessage(result || 'Failed to delete book.')
                return
            }

            setBookMessage('Book deleted successfully!')

            if (editingBookId === id) resetBookForm()

            await fetchBooks()
            await fetchLoans()
            await fetchRequests()
        } catch {
            setBookMessage('Unable to delete book.')
        }
    }

    const resetMemberForm = () => {
        setMemberName('')
        setMemberEmail('')
        setMemberPhone('')
        setRegistrationDate(todayDate)
        setEditingMemberId(null)
    }

    const handleMemberSubmit = async (event) => {
        event.preventDefault()
        setMemberMessage('')

        const memberData = {
            name: memberName.trim(),
            email: memberEmail.trim(),
            phone: memberPhone.trim(),
            registrationDate
        }

        try {
            const response = await apiFetch(
                editingMemberId
                    ? `/members/${editingMemberId}`
                    : '/members',
                {
                    method: editingMemberId ? 'PUT' : 'POST',
                    headers: { 'Content-Type': 'application/json' },
                    body: JSON.stringify(memberData)
                }
            )

            const result = await response.text()

            if (!response.ok) {
                setMemberMessage(result || 'Member operation failed.')
                return
            }

            setMemberMessage(
                editingMemberId
                    ? 'Member updated successfully!'
                    : 'Member added successfully!'
            )

            resetMemberForm()
            await fetchMembers()
        } catch {
            setMemberMessage('Unable to connect to backend.')
        }
    }

    const handleMemberEdit = (member) => {
        setEditingMemberId(member.id)
        setMemberName(member.name)
        setMemberEmail(member.email)
        setMemberPhone(member.phone || '')
        setRegistrationDate(member.registrationDate || '')
        setActiveSection('add-member')
    }

    const handleMemberDelete = async (id) => {
        if (!window.confirm('Are you sure you want to delete this member?')) return

        try {
            const response = await apiFetch(`/members/${id}`, {
                method: 'DELETE'
            })

            const result = await response.text()

            if (!response.ok) {
                setMemberMessage(result || 'Failed to delete member.')
                return
            }

            setMemberMessage('Member deleted successfully!')
            await fetchMembers()
            await fetchLoans()
            await fetchRequests()
        } catch {
            setMemberMessage('Unable to delete member.')
        }
    }

    const handleIssueBook = async (event) => {
        event.preventDefault()
        setLoanMessage('')

        if (!selectedBookId || !selectedMemberId) {
            setLoanMessage('Please select a book and a member.')
            return
        }

        if (!dueDate || dueDate <= issueDate) {
            setLoanMessage('Due date must be after the issue date.')
            return
        }

        const loanData = {
            bookId: Number(selectedBookId),
            memberId: Number(selectedMemberId),
            issueDate,
            dueDate,
            returnDate: null
        }

        try {
            const response = await apiFetch('/loans/issue', {
                method: 'POST',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify(loanData)
            })

            const result = await response.text()

            if (!response.ok) {
                setLoanMessage(result || 'Unable to issue book.')
                return
            }

            setLoanMessage(result || 'Book issued successfully!')
            setSelectedBookId('')
            setSelectedMemberId('')
            setDueDate('')
            await fetchLoans()
            await fetchBooks()
        } catch {
            setLoanMessage('Unable to connect to backend.')
        }
    }

    const handleReturnBook = async (loanId) => {
        if (!window.confirm('Are you sure you want to return this book?')) return

        const returnDate = todayDate

        try {
            const response = await apiFetch(
                `/loans/return/${loanId}?returnDate=${returnDate}`,
                { method: 'PUT' }
            )

            const result = await response.text()

            if (!response.ok) {
                setLoanMessage(result || 'Unable to return book.')
                return
            }

            setLoanMessage(result || 'Book returned successfully!')
            await fetchLoans()
            await fetchBooks()
        } catch {
            setLoanMessage('Unable to connect to backend.')
        }
    }

    const handleBookRequest = async (bookId) => {
        setRequestMessage('')
        setRequestingBookId(bookId)

        try {
            const response = await apiFetch('/requests', {
                method: 'POST',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify({ bookId })
            })

            const result = await response.text()

            if (!response.ok) {
                setRequestMessage(result || 'Book request failed.')
                return
            }

            setRequestMessage(result || 'Book request submitted!')
            await fetchRequests()
        } catch {
            setRequestMessage('Unable to connect to backend.')
        } finally {
            setRequestingBookId(null)
        }
    }

    const handleApprovalDateChange = (requestId, value) => {
        setApprovalDueDates(previous => ({
            ...previous,
            [requestId]: value
        }))
    }

    const handleApproveRequest = async (id) => {
        const selectedDueDate = approvalDueDates[id]

        if (!selectedDueDate) {
            setRequestMessage('Please select a due date before approving this request.')
            return
        }

        if (selectedDueDate <= todayDate) {
            setRequestMessage('Due date must be after today.')
            return
        }

        if (!window.confirm(`Approve this request with due date ${selectedDueDate}?`)) return

        setRequestMessage('')
        setApprovingRequestId(id)

        try {
            const response = await apiFetch(`/requests/${id}/approve`, {
                method: 'PUT',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify({ dueDate: selectedDueDate })
            })

            const result = await response.text()

            if (!response.ok) {
                setRequestMessage(result || 'Unable to approve request.')
                return
            }

            setRequestMessage(result || 'Request approved successfully!')

            setApprovalDueDates(previous => {
                const updated = { ...previous }
                delete updated[id]
                return updated
            })

            await fetchRequests()
            await fetchLoans()
            await fetchBooks()
        } catch {
            setRequestMessage('Unable to connect to backend.')
        } finally {
            setApprovingRequestId(null)
        }
    }

    const handleRejectRequest = async (id) => {
        if (!window.confirm('Are you sure you want to reject this request?')) return

        setRequestMessage('')

        try {
            const response = await apiFetch(`/requests/${id}/reject`, {
                method: 'PUT'
            })

            const result = await response.text()

            if (!response.ok) {
                setRequestMessage(result || 'Unable to reject request.')
                return
            }

            setRequestMessage(result || 'Request rejected successfully!')
            await fetchRequests()
        } catch {
            setRequestMessage('Unable to connect to backend.')
        }
    }

    const filteredBooks = books.filter(book =>
        [book.title, book.author, book.isbn].some(value =>
            (value || '').toLowerCase().includes(bookSearch.toLowerCase())
        )
    )

    const filteredMembers = members.filter(member =>
        [member.name, member.email, member.phone].some(value =>
            (value || '').toLowerCase().includes(memberSearch.toLowerCase())
        )
    )

    // History snapshots: deleted records ka original naam show hoga.
    const getBookTitle = (record) => {
        return record?.bookTitle ||
            books.find(book => book.id === record?.bookId)?.title ||
            'Deleted Book'
    }

    const getMemberName = (record) => {
        if (record?.memberId == null) {
            return record?.memberName
                ? `${record.memberName} (Past Member)`
                : 'Past Member'
        }

        return members.find(member => member.id === record.memberId)?.name ||
            record?.memberName ||
            'Past Member'
    }

    const availableBooks = books.filter(book => book.quantity > 0)
    const activeLoans = loans.filter(loan => !loan.returnDate).length
    const returnedLoans = loans.filter(loan => loan.returnDate).length

    const overdueLoans = loans.filter(
        loan => !loan.returnDate && loan.dueDate && loan.dueDate < todayDate
    ).length

    const availableCopies = books.reduce(
        (total, book) => total + Number(book.quantity || 0), 0
    )

    const pendingRequests = requests.filter(
        request => request.status === 'PENDING'
    ).length

    const navigate = (section) => {
        setActiveSection(section)
        setSidebarOpen(false)
    }

    const menuItems = [
        { id: 'dashboard', label: 'Dashboard' },
        { id: 'books', label: 'Books' },
        ...(isAdmin ? [
            { id: 'members', label: 'Members' },
            { id: 'requests', label: 'Book Requests' },
            { id: 'loans', label: 'Loans & Returns' },
            { id: 'add-book', label: 'Add New Book' },
            { id: 'add-member', label: 'Add Member' },
            { id: 'issue-book', label: 'Issue a Book' }
        ] : [
            { id: 'my-requests', label: 'My Requests' },
            { id: 'loans', label: 'My Loans' }
        ])
    ]

    const pageTitles = {
        dashboard: 'Dashboard',
        books: 'Books',
        members: 'Library Members',
        requests: 'Book Requests',
        'my-requests': 'My Book Requests',
        loans: isAdmin ? 'Loans & Returns' : 'My Loans',
        'add-book': editingBookId ? 'Update Book' : 'Add New Book',
        'add-member': editingMemberId ? 'Update Member' : 'Add New Member',
        'issue-book': 'Issue a Book'
    }

    if (authLoading) {
        return (
            <div className="auth-screen">
                <div className="auth-card auth-loading-card">
                    <div className="auth-logo">L</div>
                    <h2>LibraryMS</h2>
                    <p>Checking your session...</p>
                </div>
            </div>
        )
    }

    if (!currentUser) {
        return (
            <div className="auth-screen">
                <div className="auth-card">
                    <section className="auth-showcase">
                        <div className="auth-showcase-content">
                            <div className="auth-brand-row">
                                <div className="auth-logo">L</div>
                                <span>LibraryMS</span>
                            </div>
                            <h1>Your library,<br />made simpler.</h1>
                            <p className="auth-showcase-text">
                                Discover books, send borrowing requests and keep every loan organized in one place.
                            </p>
                            <div className="auth-points">
                                <div><strong>Browse the collection</strong><span>Search every title by name, author or ISBN.</span></div>
                                <div><strong>Request in one click</strong><span>Students request books and follow the status.</span></div>
                                <div><strong>Stay organized</strong><span>Librarians manage members, loans and returns.</span></div>
                            </div>
                        </div>
                        <div className="auth-shelf" aria-hidden="true">
                            <span /><span /><span /><span /><span /><span /><span /><span /><span /><span />
                        </div>
                    </section>

                    <section className="auth-form-side">
                        <div className="auth-form-inner">
                            <div className="auth-mobile-brand"><span className="auth-logo small">L</span> LibraryMS</div>

                            <div className="auth-tabs">
                                <button type="button" className={`auth-tab ${!showRegister ? 'active' : ''}`} onClick={() => { setShowRegister(false); setAuthMessage('') }}>Sign in</button>
                                <button type="button" className={`auth-tab ${showRegister ? 'active' : ''}`} onClick={() => { setShowRegister(true); setAuthMessage('') }}>Register</button>
                            </div>

                            <h2>{showRegister ? 'Create your account' : 'Welcome back'}</h2>
                            <p className="auth-subtitle">
                                {showRegister
                                    ? 'Register as a student to browse and request books.'
                                    : 'Sign in to continue to your library dashboard.'}
                            </p>

                            <form onSubmit={showRegister ? handleRegister : handleLogin} className="auth-form">
                                {showRegister && (
                                    <div className="field">
                                        <label>Full Name</label>
                                        <input value={registerName} onChange={e => setRegisterName(e.target.value)} placeholder="Enter your full name" autoComplete="name" required />
                                    </div>
                                )}

                                <div className="field">
                                    <label>Email Address</label>
                                    <input
                                        type="email"
                                        value={showRegister ? registerEmail : loginEmail}
                                        onChange={e => showRegister ? setRegisterEmail(e.target.value) : setLoginEmail(e.target.value)}
                                        placeholder="name@example.com"
                                        autoComplete="email"
                                        required
                                    />
                                </div>

                                <div className="field">
                                    <label>Password</label>
                                    <div className="password-wrap">
                                        <input
                                            type={showPassword ? 'text' : 'password'}
                                            value={showRegister ? registerPassword : loginPassword}
                                            onChange={e => showRegister ? setRegisterPassword(e.target.value) : setLoginPassword(e.target.value)}
                                            placeholder={showRegister ? 'At least 8 characters' : 'Enter your password'}
                                            autoComplete={showRegister ? 'new-password' : 'current-password'}
                                            minLength={showRegister ? 8 : undefined}
                                            required
                                        />
                                        <button type="button" className="password-toggle" onClick={() => setShowPassword(!showPassword)}>
                                            {showPassword ? 'Hide' : 'Show'}
                                        </button>
                                    </div>
                                </div>

                                {showRegister && (
                                    <div className="field">
                                        <label>Phone Number</label>
                                        <input type="tel" value={registerPhone} onChange={e => setRegisterPhone(e.target.value)} placeholder="Enter phone number" autoComplete="tel" required />
                                    </div>
                                )}

                                <button className="primary-btn auth-submit" type="submit" disabled={submitting}>
                                    {submitting
                                        ? (showRegister ? 'Creating account...' : 'Signing in...')
                                        : (showRegister ? 'Create Account' : 'Sign In')}
                                </button>
                            </form>

                            {serverSlow && (
                                <p className="message auth-message">
                                    The server is starting up and can take up to a minute. You can sign in now, it will go through once the server is ready.
                                </p>
                            )}

                            {authMessage && (
                                <p className={`message auth-message ${authMessage.startsWith('Registration successful') ? 'message-ok' : 'message-error'}`}>
                                    {authMessage}
                                </p>
                            )}
                        </div>
                    </section>
                </div>
            </div>
        )
    }

    return (
        <div className="dashboard-layout">
            {sidebarOpen && (
                <button className="sidebar-overlay" onClick={() => setSidebarOpen(false)} aria-label="Close menu" />
            )}

            <aside className={`sidebar ${sidebarOpen ? 'sidebar-open' : ''}`}>
                <div className="brand">
                    <div className="brand-mark">L</div>
                    <div><strong>LibraryMS</strong><small>Library portal</small></div>
                </div>

                <div className="sidebar-user">
                    <div className="avatar">{(currentUser.name || 'U').charAt(0).toUpperCase()}</div>
                    <div className="sidebar-user-info">
                        <strong>{currentUser.name}</strong>
                        <small>{isAdmin ? 'Administrator' : 'Student Account'}</small>
                    </div>
                </div>

                <nav className="side-navigation">
                    <p className="menu-heading">Menu</p>
                    {menuItems.map(item => (
                        <button
                            key={item.id}
                            className={`menu-link ${activeSection === item.id ? 'active' : ''}`}
                            onClick={() => navigate(item.id)}
                        >
                            <span className="menu-indicator" />
                            {item.label}
                        </button>
                    ))}
                </nav>

                <div className="sidebar-bottom">
                    <div className="sidebar-note">
                        <strong>LibraryMS</strong>
                        <span>Library Management System</span>
                    </div>
                    <button className="logout-btn" onClick={handleLogout}>Log out</button>
                </div>
            </aside>

            <main className="main-area">
                <header className="topbar">
                    <div className="topbar-left">
                        <button className="mobile-menu" onClick={() => setSidebarOpen(true)} aria-label="Open menu">Menu</button>
                        <div>
                            <span className="breadcrumb">LibraryMS</span>
                            <strong>{pageTitles[activeSection] || 'Dashboard'}</strong>
                        </div>
                    </div>
                    <div className="topbar-right">
                        <div className="top-user">
                            <div className="avatar small-avatar">{(currentUser.name || 'U').charAt(0).toUpperCase()}</div>
                            <span>{currentUser.name}</span>
                        </div>
                        <span className="role-label">{isAdmin ? 'Admin' : 'Student'}</span>
                    </div>
                </header>

                <div className="page-content">
                    {activeSection === 'dashboard' && (
                        <>
                            <div className="page-heading">
                                <div>
                                    <h1>Welcome back, {currentUser.name}</h1>
                                    <p>Here is what's happening in your library today.</p>
                                </div>
                                <button className="secondary-btn" onClick={() => { fetchBooks(); fetchLoans(); fetchRequests(); if (isAdmin) fetchMembers() }}>
                                    Refresh data
                                </button>
                            </div>

                            <div className="stats-grid">
                                <div className="stat-card"><span className="stat-label">Total Book Titles</span><strong>{books.length}</strong><small>Books in collection</small></div>
                                <div className="stat-card"><span className="stat-label">Available Copies</span><strong>{availableCopies}</strong><small>Ready to issue</small></div>
                                {isAdmin && <div className="stat-card"><span className="stat-label">Total Members</span><strong>{members.length}</strong><small>Registered members</small></div>}
                                <div className="stat-card"><span className="stat-label">{isAdmin ? 'Total Loans' : 'My Loans'}</span><strong>{loans.length}</strong><small>Loan records</small></div>
                                <div className="stat-card"><span className="stat-label">Active Loans</span><strong>{activeLoans}</strong><small>Currently issued</small></div>
                                <div className="stat-card"><span className="stat-label">Returned Books</span><strong>{returnedLoans}</strong><small>Successfully returned</small></div>
                                <div className="stat-card"><span className="stat-label">Overdue Books</span><strong className={overdueLoans ? 'stat-danger' : ''}>{overdueLoans}</strong><small>Past their due date</small></div>
                                <div className="stat-card"><span className="stat-label">{isAdmin ? 'Pending Requests' : 'My Requests'}</span><strong>{isAdmin ? pendingRequests : requests.length}</strong><small>Book request records</small></div>
                            </div>

                            <div className="content-panel">
                                <div className="panel-heading">
                                    <div><h2>Recent Books</h2><p>Latest books in the library collection</p></div>
                                    <button className="text-btn" onClick={() => navigate('books')}>View all books</button>
                                </div>
                                <div className="table-wrap">
                                    <table>
                                        <thead><tr><th>Book ID</th><th>Book Title</th><th>Author</th><th>ISBN</th><th>Available Copies</th></tr></thead>
                                        <tbody>
                                        {books.slice(0, 5).map(book => (
                                            <tr key={book.id}>
                                                <td>#{book.id}</td><td className="table-primary">{book.title}</td><td>{book.author}</td><td>{book.isbn || '—'}</td>
                                                <td><span className={`quantity-badge ${book.quantity > 0 ? 'available' : 'unavailable'}`}>{book.quantity}</span></td>
                                            </tr>
                                        ))}
                                        {!books.length && <tr><td colSpan="5" className="empty-cell">No books available.</td></tr>}
                                        </tbody>
                                    </table>
                                </div>
                            </div>

                            <div className="content-panel">
                                <div className="panel-heading"><div><h2>Loan Summary</h2><p>Current book issue activity</p></div><button className="text-btn" onClick={() => navigate('loans')}>View loans</button></div>
                                <div className="summary-row">
                                    <div><span>Active</span><strong>{activeLoans}</strong></div>
                                    <div><span>Returned</span><strong>{returnedLoans}</strong></div>
                                    <div><span>Overdue</span><strong>{overdueLoans}</strong></div>
                                </div>
                            </div>
                        </>
                    )}

                    {activeSection === 'books' && (
                        <div className="content-panel">
                            <div className="panel-heading">
                                <div><h1>{isAdmin ? 'Manage Books' : 'Library Books'}</h1><p>{isAdmin ? 'View, search, update and manage your book collection.' : 'Browse available books and request the ones you need.'}</p></div>
                                {isAdmin && <button className="primary-btn" onClick={() => { resetBookForm(); navigate('add-book') }}>Add New Book</button>}
                            </div>
                            <div className="table-toolbar">
                                <input className="table-search" value={bookSearch} onChange={e => setBookSearch(e.target.value)} placeholder="Search title, author or ISBN..." />
                                <span>{filteredBooks.length} book(s) found</span>
                            </div>
                            {bookMessage && <p className="message">{bookMessage}</p>}
                            {loadingBooks ? <p className="loading-text">Loading books...</p> : (
                                <div className="table-wrap"><table>
                                    <thead><tr><th>ID</th><th>Book Title</th><th>Author</th><th>ISBN</th><th>Quantity</th><th>Status</th><th>Actions</th></tr></thead>
                                    <tbody>
                                    {filteredBooks.map(book => (
                                        <tr key={book.id}>
                                            <td>#{book.id}</td><td className="table-primary">{book.title}</td><td>{book.author}</td><td>{book.isbn || '—'}</td><td>{book.quantity}</td>
                                            <td><span className={`status-badge ${book.quantity > 0 ? 'status-approved' : 'status-rejected'}`}>{book.quantity > 0 ? 'Available' : 'Out of stock'}</span></td>
                                            <td><div className="table-actions">
                                                {isAdmin ? <><button className="action-btn" onClick={() => handleBookEdit(book)}>Edit</button><button className="action-btn danger-action" onClick={() => handleBookDelete(book.id)}>Delete</button></> :
                                                    <button className="action-btn" disabled={book.quantity <= 0 || requestingBookId === book.id} onClick={() => handleBookRequest(book.id)}>{requestingBookId === book.id ? 'Sending...' : 'Request'}</button>}
                                            </div></td>
                                        </tr>
                                    ))}
                                    {!filteredBooks.length && <tr><td colSpan="7" className="empty-cell">No matching books found.</td></tr>}
                                    </tbody>
                                </table></div>
                            )}
                            {isStudent && requestMessage && <p className="message">{requestMessage}</p>}
                        </div>
                    )}

                    {activeSection === 'members' && isAdmin && (
                        <div className="content-panel">
                            <div className="panel-heading"><div><h1>Library Members</h1><p>Manage registered library members.</p></div><button className="primary-btn" onClick={() => { resetMemberForm(); navigate('add-member') }}>Add Member</button></div>
                            <div className="table-toolbar"><input className="table-search" value={memberSearch} onChange={e => setMemberSearch(e.target.value)} placeholder="Search name, email or phone..." /><span>{filteredMembers.length} member(s) found</span></div>
                            {memberMessage && <p className="message">{memberMessage}</p>}
                            {loadingMembers ? <p className="loading-text">Loading members...</p> : (
                                <div className="table-wrap"><table>
                                    <thead><tr><th>ID</th><th>Member Name</th><th>Email Address</th><th>Phone</th><th>Registration Date</th><th>Actions</th></tr></thead>
                                    <tbody>
                                    {filteredMembers.map(member => (
                                        <tr key={member.id}><td>#{member.id}</td><td className="table-primary">{member.name}</td><td>{member.email}</td><td>{member.phone || '—'}</td><td>{member.registrationDate || '—'}</td>
                                            <td><div className="table-actions"><button className="action-btn" onClick={() => handleMemberEdit(member)}>Edit</button><button className="action-btn danger-action" onClick={() => handleMemberDelete(member.id)}>Delete</button></div></td>
                                        </tr>
                                    ))}
                                    {!filteredMembers.length && <tr><td colSpan="6" className="empty-cell">No members found.</td></tr>}
                                    </tbody>
                                </table></div>
                            )}
                        </div>
                    )}

                    {activeSection === 'requests' && isAdmin && (
                        <div className="content-panel">
                            <div className="panel-heading"><div><h1>Student Book Requests</h1><p>Choose a due date before approving each request.</p></div><span className="count-pill">{pendingRequests} Pending</span></div>
                            {requestMessage && <p className="message">{requestMessage}</p>}
                            {loadingRequests ? <p className="loading-text">Loading requests...</p> : (
                                <div className="table-wrap"><table className="requests-table">
                                    <thead><tr><th>Request ID</th><th>Book</th><th>Student</th><th>Request Date</th><th>Status</th><th>Processed Date</th><th>Due Date & Actions</th></tr></thead>
                                    <tbody>
                                    {requests.map(request => (
                                        <tr key={request.id}>
                                            <td>#{request.id}</td>
                                            <td className="table-primary">{getBookTitle(request)}</td>
                                            <td>{getMemberName(request)}</td>
                                            <td>{request.requestDate}</td>
                                            <td><span className={`status-badge ${request.status === 'APPROVED' ? 'status-approved' : request.status === 'REJECTED' ? 'status-rejected' : 'status-pending'}`}>{request.status}</span></td>
                                            <td>{request.processedDate || '—'}</td>
                                            <td>
                                                {request.status === 'PENDING' ? (
                                                    <div className="request-actions">
                                                        <input type="date" aria-label={`Due date for request ${request.id}`} min={tomorrowDate} value={approvalDueDates[request.id] || ''} onChange={e => handleApprovalDateChange(request.id, e.target.value)} />
                                                        <button className="action-btn approve-action" disabled={approvingRequestId === request.id} onClick={() => handleApproveRequest(request.id)}>
                                                            {approvingRequestId === request.id ? 'Approving...' : 'Approve'}
                                                        </button>
                                                        <button className="action-btn danger-action" onClick={() => handleRejectRequest(request.id)}>Reject</button>
                                                    </div>
                                                ) : '—'}
                                            </td>
                                        </tr>
                                    ))}
                                    {!requests.length && <tr><td colSpan="7" className="empty-cell">No book requests found.</td></tr>}
                                    </tbody>
                                </table></div>
                            )}
                        </div>
                    )}

                    {activeSection === 'my-requests' && isStudent && (
                        <div className="content-panel">
                            <div className="panel-heading"><div><h1>My Book Requests</h1><p>Track the status of your book requests.</p></div><span className="count-pill">{pendingRequests} Pending</span></div>
                            {requestMessage && <p className="message">{requestMessage}</p>}
                            {loadingRequests ? <p className="loading-text">Loading requests...</p> : (
                                <div className="table-wrap"><table>
                                    <thead><tr><th>Request ID</th><th>Book</th><th>Request Date</th><th>Status</th><th>Processed Date</th></tr></thead>
                                    <tbody>
                                    {requests.map(request => (
                                        <tr key={request.id}>
                                            <td>#{request.id}</td>
                                            <td className="table-primary">{getBookTitle(request)}</td>
                                            <td>{request.requestDate}</td>
                                            <td><span className={`status-badge ${request.status === 'APPROVED' ? 'status-approved' : request.status === 'REJECTED' ? 'status-rejected' : 'status-pending'}`}>{request.status}</span></td>
                                            <td>{request.processedDate || 'Waiting for admin'}</td>
                                        </tr>
                                    ))}
                                    {!requests.length && <tr><td colSpan="5" className="empty-cell">You have not submitted any requests yet.</td></tr>}
                                    </tbody>
                                </table></div>
                            )}
                        </div>
                    )}

                    {activeSection === 'loans' && (
                        <div className="content-panel">
                            <div className="panel-heading"><div><h1>{isAdmin ? 'Book Issues & Returns' : 'My Loan History'}</h1><p>{isAdmin ? 'View issued books and manage returns.' : 'View your issued books and return history.'}</p></div></div>
                            <div className="mini-stats"><div><span>Total</span><strong>{loans.length}</strong></div><div><span>Active</span><strong>{activeLoans}</strong></div><div><span>Returned</span><strong>{returnedLoans}</strong></div><div><span>Overdue</span><strong>{overdueLoans}</strong></div></div>
                            {loanMessage && <p className="message">{loanMessage}</p>}
                            {loadingLoans ? <p className="loading-text">Loading loans...</p> : (
                                <div className="table-wrap"><table>
                                    <thead><tr><th>Loan ID</th><th>Book</th>{isAdmin && <th>Member</th>}<th>Issue Date</th><th>Due Date</th><th>Return Date</th><th>Status</th>{isAdmin && <th>Action</th>}</tr></thead>
                                    <tbody>
                                    {loans.map(loan => {
                                        const status = loan.returnDate ? 'Returned' : loan.dueDate && loan.dueDate < todayDate ? 'Overdue' : 'Issued'
                                        return (
                                            <tr key={loan.id}>
                                                <td>#{loan.id}</td>
                                                <td className="table-primary">{getBookTitle(loan)}</td>
                                                {isAdmin && <td>{getMemberName(loan)}</td>}
                                                <td>{loan.issueDate}</td>
                                                <td>{loan.dueDate}</td>
                                                <td>{loan.returnDate || 'Not returned'}</td>
                                                <td><span className={`status-badge ${status === 'Returned' ? 'status-approved' : status === 'Overdue' ? 'status-rejected' : 'status-pending'}`}>{status}</span></td>
                                                {isAdmin && <td>{!loan.returnDate ? <button className="action-btn" onClick={() => handleReturnBook(loan.id)}>Return Book</button> : '—'}</td>}
                                            </tr>
                                        )
                                    })}
                                    {!loans.length && <tr><td colSpan={isAdmin ? 8 : 6} className="empty-cell">No loan records found.</td></tr>}
                                    </tbody>
                                </table></div>
                            )}
                        </div>
                    )}

                    {activeSection === 'add-book' && isAdmin && (
                        <div className="content-panel form-panel">
                            <div className="panel-heading"><div><h1>{editingBookId ? 'Update Book' : 'Add New Book'}</h1><p>Enter the book information below.</p></div></div>
                            <form className="data-form" onSubmit={handleBookSubmit}>
                                <div className="form-grid">
                                    <div className="field"><label>Book Title</label><input value={bookTitle} onChange={e => setBookTitle(e.target.value)} placeholder="Enter book title" required /></div>
                                    <div className="field"><label>Author Name</label><input value={bookAuthor} onChange={e => setBookAuthor(e.target.value)} placeholder="Enter author name" required /></div>
                                    <div className="field"><label>ISBN</label><input value={bookIsbn} onChange={e => setBookIsbn(e.target.value)} placeholder="Enter ISBN (optional)" /></div>
                                    <div className="field"><label>Quantity</label><input type="number" min="0" value={bookQuantity} onChange={e => setBookQuantity(e.target.value)} placeholder="Enter quantity" required /></div>
                                </div>
                                <div className="form-buttons"><button className="primary-btn" type="submit">{editingBookId ? 'Update Book' : 'Save Book'}</button>{editingBookId && <button className="secondary-btn" type="button" onClick={resetBookForm}>Cancel</button>}</div>
                                {bookMessage && <p className="message">{bookMessage}</p>}
                            </form>
                        </div>
                    )}

                    {activeSection === 'add-member' && isAdmin && (
                        <div className="content-panel form-panel">
                            <div className="panel-heading"><div><h1>{editingMemberId ? 'Update Member' : 'Register New Member'}</h1><p>Enter member information below.</p></div></div>
                            <form className="data-form" onSubmit={handleMemberSubmit}>
                                <div className="form-grid">
                                    <div className="field"><label>Member Name</label><input value={memberName} onChange={e => setMemberName(e.target.value)} placeholder="Enter full name" required /></div>
                                    <div className="field"><label>Email Address</label><input type="email" value={memberEmail} onChange={e => setMemberEmail(e.target.value)} placeholder="Enter email address" required /></div>
                                    <div className="field"><label>Phone Number</label><input type="tel" value={memberPhone} onChange={e => setMemberPhone(e.target.value)} placeholder="Enter phone number" required /></div>
                                    <div className="field"><label>Registration Date</label><input type="date" value={registrationDate} onChange={e => setRegistrationDate(e.target.value)} required /></div>
                                </div>
                                <div className="form-buttons"><button className="primary-btn" type="submit">{editingMemberId ? 'Update Member' : 'Save Member'}</button>{editingMemberId && <button className="secondary-btn" type="button" onClick={resetMemberForm}>Cancel</button>}</div>
                                {memberMessage && <p className="message">{memberMessage}</p>}
                            </form>
                        </div>
                    )}

                    {activeSection === 'issue-book' && isAdmin && (
                        <div className="content-panel form-panel">
                            <div className="panel-heading"><div><h1>Issue a Book</h1><p>Select a book and member to create a new loan.</p></div></div>
                            <form className="data-form" onSubmit={handleIssueBook}>
                                <div className="form-grid">
                                    <div className="field"><label>Select Book</label><select value={selectedBookId} onChange={e => setSelectedBookId(e.target.value)} required><option value="">Choose a book</option>{availableBooks.map(book => <option key={book.id} value={book.id}>{book.title} — Available: {book.quantity}</option>)}</select></div>
                                    <div className="field"><label>Select Member</label><select value={selectedMemberId} onChange={e => setSelectedMemberId(e.target.value)} required><option value="">Choose a member</option>{members.map(member => <option key={member.id} value={member.id}>{member.name} — ID: {member.id}</option>)}</select></div>
                                    <div className="field"><label>Issue Date</label><input type="date" value={issueDate} onChange={e => setIssueDate(e.target.value)} required /></div>
                                    <div className="field"><label>Due Date</label><input type="date" min={issueDate} value={dueDate} onChange={e => setDueDate(e.target.value)} required /></div>
                                </div>
                                <div className="form-buttons"><button className="primary-btn" type="submit" disabled={!availableBooks.length || !members.length}>Issue Book</button></div>
                                {loanMessage && <p className="message">{loanMessage}</p>}
                            </form>
                        </div>
                    )}

                    <footer className="app-footer">LibraryMS, Library Management System, 2026</footer>
                </div>
            </main>
        </div>
    )
}

export default App
