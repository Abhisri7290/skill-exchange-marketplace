import { useEffect, useState } from "react";
import "./App.css";

const API_BASE_URL =  import.meta.env.VITE_API_BASE_URL || "http://localhost:8080";

const getServiceIcon = (category = "") => {
  const icons = {
    Programming: "💻",
    Development: "🌐",
    Design: "🎨",
    Technology: "🗄️",
    Career: "🚀",
    Education: "📚",
  };

  return icons[category] || "✨";
};

const mapService = (service) => ({
  id: service.id,
  title: service.title,
  category: service.category || "Other",
  provider: `Provider #${service.providerId}`,
  providerId: service.providerId,
  price: Number(service.price ?? 0),
  rating: Number(service.averageRating ?? 0),
  reviews: Number(service.totalReviews ?? 0),
  icon: getServiceIcon(service.category),
  description:
    service.description || "Explore this service and learn something new.",
});

function App() {
  const [search, setSearch] = useState("");
  const [selectedCategory, setSelectedCategory] = useState("All");
  const [showLogin, setShowLogin] = useState(false);
  const [showRegister, setShowRegister] = useState(false);
  const [fullName, setFullName] = useState("");
  const [email, setEmail] = useState("");
  const [password, setPassword] = useState("");
  const [role, setRole] = useState("CUSTOMER");
  const [authLoading, setAuthLoading] = useState(false);
  const [authError, setAuthError] = useState("");
  const [authMessage, setAuthMessage] = useState("");
  const [reviewingBookingId, setReviewingBookingId] = useState(null);
  const [reviewRating, setReviewRating] = useState(5);
  const [showProviderProfile, setShowProviderProfile] = useState(false);
  const [selectedProviderId, setSelectedProviderId] = useState(null);
  const [reviewComment, setReviewComment] = useState("");
  const [reviewLoading, setReviewLoading] = useState(false);
  const [reviewMessage, setReviewMessage] = useState("");
  const [reviewError, setReviewError] = useState("");
  const [selectedService, setSelectedService] = useState(null);
  const [showServiceDetails, setShowServiceDetails] = useState(false);
  const [providerServices, setProviderServices] = useState([]);
  const [providerServicesLoading, setProviderServicesLoading] = useState(false);
  const [providerServicesError, setProviderServicesError] = useState("");
  const [serviceActionMessage, setServiceActionMessage] = useState("");
  const [providerProfile, setProviderProfile] = useState(null);
  const [providerProfileServices, setProviderProfileServices] = useState([]);
  const [providerProfileReviews, setProviderProfileReviews] = useState([]);
  const [providerRatingSummary, setProviderRatingSummary] = useState(null);
  const [providerProfileLoading, setProviderProfileLoading] = useState(false);
  const [providerProfileError, setProviderProfileError] = useState("");
  const [newService, setNewService] = useState({
  title: "",
  description: "",
  category: "",
  price: "",
});
  const [editingServiceId, setEditingServiceId] = useState(null);

  const [editService, setEditService] = useState({
    title: "",
    description: "",
    category: "",
    price: "",
  });

  const [updatingService, setUpdatingService] = useState(false);
  const [creatingService, setCreatingService] = useState(false);
  const [createServiceError, setCreateServiceError] = useState("");
  const [currentUser, setCurrentUser] = useState(() => {
      try {
        const savedUser = localStorage.getItem("skillExchangeUser");
        return savedUser ? JSON.parse(savedUser) : null;
      } catch {
        return null;
      }
    });
  const [showDashboard, setShowDashboard] = useState(false);
  const [services, setServices] = useState([]);
  const [searchKeyword, setSearchKeyword] = useState("");
  const [sortOrder, setSortOrder] = useState("");
  const [currentPage, setCurrentPage] = useState(0);
  const [totalPages, setTotalPages] = useState(0);
  const [loadingServices, setLoadingServices] = useState(true);
  const [servicesError, setServicesError] = useState("");
  const [bookings, setBookings] = useState([]);
  const [bookingSubmitting, setBookingSubmitting] = useState(false);
  const [bookingsLoading, setBookingsLoading] = useState(false);
  const [bookingsError, setBookingsError] = useState("");
  const [showBookings, setShowBookings] = useState(false);
  const [providerBookings, setProviderBookings] = useState([]);
  const [providerBookingsLoading, setProviderBookingsLoading] = useState(false);
  const [providerBookingsError, setProviderBookingsError] = useState("");
  const [providerActionMessage, setProviderActionMessage] = useState("");
  const [processingBookingId, setProcessingBookingId] = useState(null);
  const [cancellingBookingId, setCancellingBookingId] = useState(null);
  const [bookingActionMessage, setBookingActionMessage] = useState("");

  const [adminStats, setAdminStats] = useState(null);
  const [adminUsers, setAdminUsers] = useState([]);
  const [adminServices, setAdminServices] = useState([]);
  const [adminBookings, setAdminBookings] = useState([]);
  const [adminLoading, setAdminLoading] = useState(false);
  const [adminError, setAdminError] = useState("");
  const [adminMessage, setAdminMessage] = useState("");
  const [adminSection, setAdminSection] = useState("overview");
  const [adminUpdatingServiceId, setAdminUpdatingServiceId] = useState(null);
  const [adminUserSearch, setAdminUserSearch] = useState("");
  const [adminUserRoleFilter, setAdminUserRoleFilter] = useState("ALL");
  const [selectedAdminUser, setSelectedAdminUser] = useState(null);
  const [adminBookingSearch, setAdminBookingSearch] = useState("");
const [adminBookingStatusFilter, setAdminBookingStatusFilter] =   useState("ALL");
const [selectedAdminBooking, setSelectedAdminBooking] = useState(null);
useEffect(() => {
  const fetchServices = async () => {
    try {
      setLoadingServices(true);
      setServicesError("");

      const params = new URLSearchParams();

          if (search.trim()) {
      params.append("keyword", search.trim());
    }
      if (selectedCategory && selectedCategory !== "All") {
          params.append("category", selectedCategory);
        }

      if (sortOrder) {
        params.append("sort", sortOrder);
      }

      params.append("page", currentPage);
      params.append("size", "10");

      const response = await fetch(
        `${API_BASE_URL}/api/services?${params.toString()}`
      );

      if (!response.ok) {
        throw new Error(`Failed to load services (HTTP ${response.status})`);
      }

      const data = await response.json();

      const serviceList = Array.isArray(data.content)
        ? data.content
        : [];

      setServices(serviceList.map(mapService));
      setTotalPages(data.totalPages || 0);

    } catch (error) {
      console.error("Error fetching services:", error);
      setServicesError("Unable to load services. Please try again.");
    } finally {
      setLoadingServices(false);
    }
  };

  fetchServices();
}, [search, selectedCategory, sortOrder, currentPage]);


    useEffect(() => {
  if (showDashboard && currentUser?.role === "PROVIDER") {
    fetchProviderBookings();
    fetchProviderServices();
  }
}, [showDashboard, currentUser]);

useEffect(() => {
  if (showDashboard && currentUser?.role === "ADMIN") {
    fetchAdminData();
  }
}, [showDashboard, currentUser]);


  const handleAuthSubmit = async (event) => {
    event.preventDefault();

    setAuthLoading(true);
    setAuthError("");
    setAuthMessage("");

    const isRegistering = showRegister;

    const endpoint = isRegistering ? "/api/auth/register" : "/api/auth/login";

    const payload = isRegistering
      ? {
          fullName: fullName.trim(),
          email: email.trim(),
          password,
          role,
        }
      : {
          email: email.trim(),
          password,
        };

    try {
      const response = await fetch(`${API_BASE_URL}${endpoint}`, {
        method: "POST",
        headers: {
          "Content-Type": "application/json",
        },
        body: JSON.stringify(payload),
      });

      const data = await response.json().catch(() => ({}));

      if (!response.ok) {
        throw new Error(
          data.error ||
            data.message ||
            `Request failed with status ${response.status}`,
        );
      }

      if (isRegistering) {
        setAuthMessage("Registration successful! You can now log in.");
        setShowRegister(false);
        setShowLogin(true);
        setPassword("");
      } else {
        if (!data.token || !data.user) {
          throw new Error(
            "The server response did not contain a token and user.",
          );
        }

        localStorage.setItem("skillExchangeToken", data.token);
        localStorage.setItem("skillExchangeUser", JSON.stringify(data.user));

        setCurrentUser(data.user);
        setShowLogin(false);
        setPassword("");
        setFullName("");
        setEmail("");
        setAuthMessage("");
      }
    } catch (error) {
      setAuthError(error.message || "Authentication failed. Please try again.");
    } finally {
      setAuthLoading(false);
    }
  };
  const fetchMyBookings = async () => {
    const token = localStorage.getItem("skillExchangeToken");

    if (!token) {
      setBookingsError("Please log in to view your bookings.");
      return;
    }

    try {
      setBookingsLoading(true);
      setBookingsError("");

      const response = await fetch(`${API_BASE_URL}/api/bookings/my-bookings`, {
        method: "GET",
        headers: {
          Authorization: `Bearer ${token}`,
          "Content-Type": "application/json",
        },
      });

      if (!response.ok) {
        throw new Error(`Unable to load bookings (HTTP ${response.status})`);
      }

      const data = await response.json();
      setBookings(Array.isArray(data) ? data : []);
    } catch (error) {
      console.error("Error fetching bookings:", error);
      setBookingsError(error.message || "Unable to load your bookings.");
    } finally {
      setBookingsLoading(false);
    }
  };
  const fetchProviderServices = async () => {
  const token = localStorage.getItem("skillExchangeToken");

  if (!token) {
    setProviderServicesError("Please log in to view your services.");
    return;
  }

  try {
    setProviderServicesLoading(true);
    setProviderServicesError("");

    const response = await fetch(
      `${API_BASE_URL}/api/services/my-listings`,
      {
        method: "GET",
        headers: {
          Authorization: `Bearer ${token}`,
          "Content-Type": "application/json",
        },
      }
    );

    if (!response.ok) {
      throw new Error(
        `Unable to load your services (HTTP ${response.status})`
      );
    }

    const data = await response.json();
    setProviderServices(Array.isArray(data) ? data : []);
  } catch (error) {
    console.error("Error fetching provider services:", error);
    setProviderServicesError(
      error.message || "Unable to load your services."
    );
  } finally {
    setProviderServicesLoading(false);
  }
};

const fetchProviderProfile = async (providerId) => {
  const token = localStorage.getItem("skillExchangeToken");

  try {
    setProviderProfileLoading(true);
    setProviderProfileError("");

    const headers = token
      ? { Authorization: `Bearer ${token}` }
      : {};

    const [profileResponse, servicesResponse, reviewsResponse] =
      await Promise.all([
        fetch(`${API_BASE_URL}/api/providers/${providerId}`, { headers }),
        fetch(`${API_BASE_URL}/api/providers/${providerId}/services`, { headers }),
        fetch(`${API_BASE_URL}/api/providers/${providerId}/reviews`, { headers }),
      ]);

    if (!profileResponse.ok) {
      throw new Error("Unable to load provider profile.");
    }

    if (!servicesResponse.ok) {
      throw new Error("Unable to load provider services.");
    }

    if (!reviewsResponse.ok) {
      throw new Error("Unable to load provider reviews.");
    }

    const profile = await profileResponse.json();
    const services = await servicesResponse.json();
    const reviews = await reviewsResponse.json();

    setProviderProfile(profile);
    setProviderProfileServices(
      Array.isArray(services) ? services.filter(service => service.active) : []
    );
    setProviderProfileReviews(
      Array.isArray(reviews) ? reviews : []
    );

  } catch (error) {
    console.error("Provider profile error:", error);
    setProviderProfileError(error.message);
  } finally {
    setProviderProfileLoading(false);
  }
};

const handleCreateService = async (e) => {
  e.preventDefault();

  const token = localStorage.getItem("skillExchangeToken");

  if (!token) {
    setCreateServiceError("Please log in again.");
    return;
  }

  try {
    setCreatingService(true);
    setCreateServiceError("");
    setServiceActionMessage("");

    const response = await fetch(`${API_BASE_URL}/api/services`, {
      method: "POST",
      headers: {
        "Content-Type": "application/json",
        Authorization: `Bearer ${token}`,
      },
      body: JSON.stringify({
        ...newService,
        price: Number(newService.price),
      }),
    });

    if (!response.ok) {
      throw new Error(`Unable to create service (HTTP ${response.status})`);
    }

    setNewService({
      title: "",
      description: "",
      category: "",
      price: "",
    });

    setServiceActionMessage("Service created successfully!");
    await fetchProviderServices();
  } catch (error) {
    console.error("Error creating service:", error);
    setCreateServiceError(error.message || "Unable to create service.");
  } finally {
    setCreatingService(false);
  }
};
const handleUpdateService = async (e) => {
  e.preventDefault();

  const token = localStorage.getItem("skillExchangeToken");

  if (!token) {
    setServiceActionMessage("Please log in again.");
    return;
  }

  try {
    setUpdatingService(true);
    setServiceActionMessage("");

    const response = await fetch(
      `${API_BASE_URL}/api/services/${editingServiceId}`,
      {
        method: "PUT",
        headers: {
          "Content-Type": "application/json",
          Authorization: `Bearer ${token}`,
        },
        body: JSON.stringify({
          ...editService,
          price: Number(editService.price),
        }),
      }
    );

    if (!response.ok) {
      throw new Error(`Unable to update service (HTTP ${response.status})`);
    }

    setEditingServiceId(null);
    setEditService({
      title: "",
      description: "",
      category: "",
      price: "",
    });

    setServiceActionMessage("Service updated successfully!");

    await fetchProviderServices();
  } catch (error) {
    console.error("Error updating service:", error);
    setServiceActionMessage(error.message || "Unable to update service.");
  } finally {
    setUpdatingService(false);
  }
};
const handleDeactivateService = async (serviceId) => {
  const token = localStorage.getItem("skillExchangeToken");

  if (!token) {
    setServiceActionMessage("Please log in again.");
    return;
  }

  const confirmed = window.confirm(
    "Are you sure you want to deactivate this service?"
  );

  if (!confirmed) return;

  try {
    setServiceActionMessage("");

    const response = await fetch(
      `${API_BASE_URL}/api/services/${serviceId}/deactivate`,
      {
        method: "PATCH",
        headers: {
          Authorization: `Bearer ${token}`,
        },
      }
    );

    if (!response.ok) {
      throw new Error(
        `Unable to deactivate service (HTTP ${response.status})`
      );
    }

    setServiceActionMessage("Service deactivated successfully!");

    await fetchProviderServices();
  } catch (error) {
    console.error("Error deactivating service:", error);
    setServiceActionMessage(
      error.message || "Unable to deactivate service."
    );
  }
};

const handleReactivateService = async (serviceId) => {
  const token = localStorage.getItem("skillExchangeToken");

  if (!token) {
    setServiceActionMessage("Please log in again.");
    return;
  }

  try {
    setServiceActionMessage("");

    const response = await fetch(
      `${API_BASE_URL}/api/services/${serviceId}/reactivate`,
      {
        method: "PATCH",
        headers: {
          Authorization: `Bearer ${token}`,
        },
      }
    );

    if (!response.ok) {
      throw new Error(
        `Unable to reactivate service (HTTP ${response.status})`
      );
    }

    setServiceActionMessage("Service reactivated successfully!");

    await fetchProviderServices();
  } catch (error) {
    console.error("Error reactivating service:", error);
    setServiceActionMessage(
      error.message || "Unable to reactivate service."
    );
  }
};

  const fetchProviderBookings = async () => {
  const token = localStorage.getItem("skillExchangeToken");

  if (!token) {
    setProviderBookingsError("Please log in to view booking requests.");
    return;
  }

  try {
    setProviderBookingsLoading(true);
    setProviderBookingsError("");

    const response = await fetch(
      `${API_BASE_URL}/api/bookings/provider-bookings`,
      {
        method: "GET",
        headers: {
          Authorization: `Bearer ${token}`,
          "Content-Type": "application/json",
        },
      }
    );

    if (!response.ok) {
      throw new Error(
        `Unable to load provider bookings (HTTP ${response.status})`
      );
    }

    const data = await response.json();
    setProviderBookings(Array.isArray(data) ? data : []);
  } catch (error) {
    console.error("Error fetching provider bookings:", error);
    setProviderBookingsError(
      error.message || "Unable to load booking requests."
    );
  } finally {
    setProviderBookingsLoading(false);
  }
};
  const handleProviderBookingAction = async (bookingId, action) => {
  const token = localStorage.getItem("skillExchangeToken");

  try {
    setProcessingBookingId(bookingId);
    setProviderActionMessage("");
    setProviderBookingsError("");

    const response = await fetch(
      `${API_BASE_URL}/api/bookings/${bookingId}/${action}`,
      {
        method: "PATCH",
        headers: {
          Authorization: `Bearer ${token}`,
          "Content-Type": "application/json",
        },
      }
    );

    const data = await response.json().catch(() => ({}));

    if (!response.ok) {
      throw new Error(
        data.message ||
          data.error ||
          `Unable to ${action} booking`
      );
    }

    setProviderActionMessage(
      `Booking #${bookingId} ${action}ed successfully.`
    );

    await fetchProviderBookings();
  } catch (error) {
    setProviderActionMessage(
      error.message || "Unable to process booking."
    );
  } finally {
    setProcessingBookingId(null);
  }
};
  const handleCancelBooking = async (bookingId) => {
    const confirmed = window.confirm(
      "Are you sure you want to cancel this booking?",
    );

    if (!confirmed) return;

    const token = localStorage.getItem("skillExchangeToken");

    try {
      setCancellingBookingId(bookingId);
      setBookingActionMessage("");

      const response = await fetch(
        `${API_BASE_URL}/api/bookings/${bookingId}/cancel`,
        {
          method: "PATCH",
          headers: {
            Authorization: `Bearer ${token}`,
            "Content-Type": "application/json",
          },
        },
      );

      const data = await response.json().catch(() => ({}));

      if (!response.ok) {
        throw new Error(
          data.message ||
            data.error ||
            `Cancellation failed (HTTP ${response.status})`,
        );
      }

      setBookingActionMessage(`Booking #${bookingId} cancelled successfully.`);

      await fetchMyBookings();
    } catch (error) {
      console.error("Cancellation error:", error);
      setBookingActionMessage(error.message || "Unable to cancel booking.");
    } finally {
      setCancellingBookingId(null);
    }
  };

const handleBookService = async (serviceListingId) => {
  if (!currentUser) {
    setShowLogin(true);
    return;
  }

  if (currentUser.role !== "CUSTOMER") {
    window.alert("Only customers can book services.");
    return;
  }

  const token = localStorage.getItem("skillExchangeToken");

  if (!token) {
    setShowLogin(true);
    return;
  }

  try {
    setBookingSubmitting(true);

    const response = await fetch(
      `${API_BASE_URL}/api/bookings/${serviceListingId}`,
      {
        method: "POST",
        headers: {
          Authorization: `Bearer ${token}`,
          "Content-Type": "application/json",
        },
      }
    );

    const data = await response.json().catch(() => ({}));

    if (!response.ok) {
      throw new Error(
        data.error ||
          data.message ||
          `Booking failed (HTTP ${response.status})`
      );
    }

    setShowServiceDetails(false);

    window.alert(
      `Booking successful!\nBooking ID: ${data.bookingId}\nStatus: ${data.status}`
    );

    await fetchMyBookings();
  } catch (error) {
    console.error("Booking error:", error);
    window.alert(error.message || "Unable to book this service.");
  } finally {
    setBookingSubmitting(false);
  }
};

  const handleSubmitReview = async (bookingId) => {
    const token = localStorage.getItem("skillExchangeToken");

    try {
      setReviewLoading(true);
      setReviewError("");
      setReviewMessage("");

      const response = await fetch(`${API_BASE_URL}/api/reviews/${bookingId}`, {
        method: "POST",
        headers: {
          "Content-Type": "application/json",
          Authorization: `Bearer ${token}`,
        },
        body: JSON.stringify({
          rating: Number(reviewRating),
          comment: reviewComment.trim(),
        }),
      });

      const data = await response.json().catch(() => ({}));

      if (!response.ok) {
        throw new Error(
          data.error ||
            data.message ||
            `Review failed (HTTP ${response.status})`,
        );
      }

      setReviewMessage("Review submitted successfully!");
      setReviewingBookingId(null);
      setReviewComment("");
      setReviewRating(5);

      await fetchMyBookings();
    } catch (error) {
      setReviewError(error.message || "Unable to submit review.");
    } finally {
      setReviewLoading(false);
    }
  };

const fetchAdminData = async () => {
  const token = localStorage.getItem("skillExchangeToken");

  if (!token) {
    setAdminError("Please log in again.");
    return;
  }

  try {
    setAdminLoading(true);
    setAdminError("");

    const headers = {
      Authorization: `Bearer ${token}`,
    };

    const [statsResponse, usersResponse, servicesResponse, bookingsResponse] =
      await Promise.all([
        fetch(`${API_BASE_URL}/api/admin/dashboard`, { headers }),
        fetch(`${API_BASE_URL}/api/admin/users`, { headers }),
        fetch(`${API_BASE_URL}/api/admin/services`, { headers }),
        fetch(`${API_BASE_URL}/api/admin/bookings`, { headers }),
      ]);

    if (
      !statsResponse.ok ||
      !usersResponse.ok ||
      !servicesResponse.ok ||
      !bookingsResponse.ok
    ) {
      throw new Error(
        "Unable to load admin data. Check your admin access and try again."
      );
    }

    const [stats, users, services, bookings] = await Promise.all([
      statsResponse.json(),
      usersResponse.json(),
      servicesResponse.json(),
      bookingsResponse.json(),
    ]);

    setAdminStats(stats);
    setAdminUsers(Array.isArray(users) ? users : []);
    setAdminServices(Array.isArray(services) ? services : []);
    setAdminBookings(Array.isArray(bookings) ? bookings : []);
  } catch (error) {
    console.error("Admin dashboard error:", error);
    setAdminError(error.message || "Unable to load admin dashboard.");
  } finally {
    setAdminLoading(false);
  }
};

const handleAdminServiceStatus = async (serviceId, active) => {
  const token = localStorage.getItem("skillExchangeToken");

  try {
    setAdminUpdatingServiceId(serviceId);
    setAdminMessage("");
    setAdminError("");

    const response = await fetch(
      `${API_BASE_URL}/api/admin/services/${serviceId}/status`,
      {
        method: "PATCH",
        headers: {
          "Content-Type": "application/json",
          Authorization: `Bearer ${token}`,
        },
        body: JSON.stringify({ active }),
      }
    );

    const data = await response.json().catch(() => ({}));

    if (!response.ok) {
      throw new Error(
        data.error || data.message || "Unable to update service status."
      );
    }

    setAdminMessage(data.message || "Service status updated.");
    await fetchAdminData();
  } catch (error) {
    setAdminError(error.message || "Unable to update service status.");
  } finally {
    setAdminUpdatingServiceId(null);
  }
};

  const categories = [
    "All",
    "Programming",
    "Development",
    "Design",
    "Technology",
    "Career",
    "Education",
  ];
  const filteredAdminUsers = adminUsers.filter((user) => {
  const searchText = adminUserSearch.trim().toLowerCase();

  const matchesSearch =
    user.fullName?.toLowerCase().includes(searchText) ||
    user.email?.toLowerCase().includes(searchText);

  const matchesRole =
    adminUserRoleFilter === "ALL" ||
    user.role === adminUserRoleFilter;

  return matchesSearch && matchesRole;
  });
    const filteredAdminBookings = adminBookings.filter((booking) => {
  const searchText = adminBookingSearch.trim().toLowerCase();

  const matchesSearch =
    String(booking.bookingId).includes(searchText) ||
    booking.customerName?.toLowerCase().includes(searchText) ||
    booking.serviceTitle?.toLowerCase().includes(searchText) ||
    booking.providerName?.toLowerCase().includes(searchText);

  const matchesStatus =
    adminBookingStatusFilter === "ALL" ||
    booking.status === adminBookingStatusFilter;

  return matchesSearch && matchesStatus;
});

 const filteredServices = services;

  return (
    <>
    <div className="app">
      <header className="navbar">
        <a className="brand" href="#home">
          <span className="brand-icon">S</span>
          <span>
            Skill<span className="brand-highlight">Exchange</span>
          </span>
        </a>

        <nav className="nav-links">
          <a href="#home" className="nav-active">
            Home
          </a>
          <a href="#services">Explore Skills</a>
          <a href="#how-it-works">How It Works</a>
        </nav>

        <div className="nav-actions">
          {currentUser ? (
            <>
              <span className="welcome-user">
                Welcome, {currentUser.fullName}
              </span>

              <button
          type="button"
          className="login-button"
          onClick={() => {
            setShowDashboard(true);

            if (currentUser.role === "PROVIDER") {
              fetchProviderBookings();
            }
          }}
        >
          Dashboard
        </button>

              <button
                type="button"
                className="login-button"
                onClick={() => {
                  localStorage.removeItem("skillExchangeToken");
                  localStorage.removeItem("skillExchangeUser");
                  setCurrentUser(null);
                  setShowDashboard(false);
                }}
              >
                Log Out
              </button>
            </>
          ) : (
            <>
              <button
                type="button"
                className="login-button"
                onClick={() => {
                  setAuthError("");
                  setAuthMessage("");
                  setShowRegister(false);
                  setShowLogin(true);
                }}
              >
                Log In
              </button>

              <button
                type="button"
                className="primary-button"
                onClick={() => {
                  setAuthError("");
                  setAuthMessage("");
                  setShowLogin(false);
                  setShowRegister(true);
                }}
              >
                Get Started
              </button>
            </>
          )}
        </div>
      </header>

  
{showProviderProfile ? (
  <main className="provider-profile-page">
    <button
      type="button"
      className="secondary-button"
      onClick={() => {
        setShowProviderProfile(false);
        setProviderProfile(null);
      }}
    >
      ← Back to Marketplace
    </button>

    {providerProfileLoading ? (
      <p>Loading provider profile...</p>
    ) : providerProfileError ? (
      <p className="error-message">{providerProfileError}</p>
    ) : providerProfile ? (
      <>
        <section className="provider-profile-header">
          <div className="provider-profile-avatar">
            {providerProfile.providerName?.charAt(0).toUpperCase()}
          </div>

          <h1>{providerProfile.providerName}</h1>
          <p>Service Provider</p>

          <div className="provider-profile-stats">
            <div>
              <strong>{Number(providerProfile.averageRating || 0).toFixed(1)} ★</strong>
              <span>Average Rating</span>
            </div>
            <div>
              <strong>{providerProfile.totalReviews || 0}</strong>
              <span>Total Reviews</span>
            </div>
            <div>
              <strong>{providerProfile.totalActiveServices || 0}</strong>
              <span>Active Services</span>
            </div>
          </div>
        </section>

        <section className="provider-profile-section">
          <h2>Services Offered</h2>

          {providerProfileServices.length === 0 ? (
            <p>No active services available.</p>
          ) : (
            <div className="services-grid">
              {providerProfileServices.map((service) => (
                <article className="service-card" key={service.id}>
                  <div className="service-category">{service.category}</div>
                  <h3>{service.title}</h3>
                  <p>{service.description}</p>
                  <div className="service-price">
                    <strong>₹{service.price}</strong>
                    <span>/ session</span>
                  </div>
                </article>
              ))}
            </div>
          )}
        </section>

        <section className="provider-profile-section">
          <h2>Customer Reviews</h2>

          {providerProfileReviews.length === 0 ? (
            <p>No reviews yet.</p>
          ) : (
            <div className="provider-reviews-list">
              {providerProfileReviews.map((review) => (
                <article className="provider-review-card" key={review.reviewId}>
                  <div className="review-header">
                    <strong>{review.customerName}</strong>
                    <span>★ {review.rating}/5</span>
                  </div>
                  <p>{review.comment || "No written comment."}</p>
                  <small>
                    {review.createdAt
                      ? new Date(review.createdAt).toLocaleDateString()
                      : ""}
                  </small>
                </article>
              ))}
            </div>
          )}
        </section>
      </>
    ) : (
      <p>Provider profile not available.</p>
    )}
  </main>
) : currentUser && showDashboard ? (

 
currentUser.role === "ADMIN" ? (
  <main className="dashboard-page admin-dashboard">
    <section className="dashboard-hero">
      <p className="dashboard-eyebrow">ADMIN WORKSPACE</p>
      <h1>Welcome, {currentUser.fullName}!</h1>
      <p>Monitor users, service listings, and marketplace bookings.</p>

      <button
        type="button"
        className="primary-button"
        onClick={() => setShowDashboard(false)}
      >
        Back to Marketplace
      </button>
    </section>

    <section className="admin-content">
      <div className="admin-heading">
        <div>
          <p className="dashboard-eyebrow">PLATFORM MANAGEMENT</p>
          <h2>Admin Dashboard</h2>
        </div>

        <button
          type="button"
          className="secondary-button"
          onClick={fetchAdminData}
          disabled={adminLoading}
        >
          {adminLoading ? "Refreshing..." : "Refresh Data"}
        </button>
      </div>

      <div className="admin-tabs">
        {["overview", "users", "services", "bookings"].map((section) => (
          <button
            key={section}
            type="button"
            className={adminSection === section ? "admin-tab active" : "admin-tab"}
            onClick={() => setAdminSection(section)}
          >
            {section.charAt(0).toUpperCase() + section.slice(1)}
          </button>
        ))}
      </div>

      {adminError && (
        <p className="auth-error" role="alert">{adminError}</p>
      )}

      {adminMessage && (
        <p className="auth-success" role="status">{adminMessage}</p>
      )}

      {adminLoading && !adminStats ? (
        <p className="admin-empty">Loading admin data...</p>
      ) : (
        <>
          {adminSection === "overview" && (
            <>
              <div className="admin-stats-grid">
                <article className="admin-stat-card">
                  <span>👥</span>
                  <p>Total Users</p>
                  <strong>{adminStats?.totalUsers ?? 0}</strong>
                </article>

                <article className="admin-stat-card">
                  <span>🎓</span>
                  <p>Customers</p>
                  <strong>{adminStats?.totalCustomers ?? 0}</strong>
                </article>

                <article className="admin-stat-card">
                  <span>🧑‍💻</span>
                  <p>Providers</p>
                  <strong>{adminStats?.totalProviders ?? 0}</strong>
                </article>

                <article className="admin-stat-card">
                  <span>🛠️</span>
                  <p>Total Services</p>
                  <strong>{adminStats?.totalServices ?? 0}</strong>
                </article>

                <article className="admin-stat-card">
                  <span>📅</span>
                  <p>Total Bookings</p>
                  <strong>{adminStats?.totalBookings ?? 0}</strong>
                </article>

                <article className="admin-stat-card">
                  <span>⭐</span>
                  <p>Total Reviews</p>
                  <strong>{adminStats?.totalReviews ?? 0}</strong>
                </article>
              </div>

              <div className="admin-overview-panels">
                <article className="admin-panel">
                  <h3>Recent Users</h3>
                  {adminUsers.slice(-5).reverse().map((user) => (
                    <div className="admin-list-row" key={user.id}>
                      <div>
                        <strong>{user.fullName}</strong>
                        <small>{user.email}</small>
                      </div>
                      <span className="admin-role">{user.role}</span>
                    </div>
                  ))}
                  {adminUsers.length === 0 && <p>No users found.</p>}
                </article>

                <article className="admin-panel">
                  <h3>Recent Bookings</h3>
                  {adminBookings.slice(-5).reverse().map((booking) => (
                    <div className="admin-list-row" key={booking.bookingId}>
                      <div>
                        <strong>{booking.serviceTitle}</strong>
                        <small>{booking.customerName}</small>
                      </div>
                      <span className={`booking-status status-${String(
                        booking.status
                      ).toLowerCase()}`}>
                        {booking.status}
                      </span>
                    </div>
                  ))}
                  {adminBookings.length === 0 && <p>No bookings found.</p>}
                </article>
              </div>
            </>
          )}

          
{adminSection === "users" && (
  <section className="admin-panel">
    <div className="admin-users-heading">
      <div>
        <h3>Registered Users</h3>
        <p>
          Search and review registered customers, providers and administrators.
        </p>
      </div>

      <span className="admin-user-count">
        {filteredAdminUsers.length} of {adminUsers.length} users
      </span>
    </div>

    <div className="admin-user-filters">
      <input
        type="text"
        placeholder="Search by name or email..."
        value={adminUserSearch}
        onChange={(event) =>
          setAdminUserSearch(event.target.value)
        }
      />

      <select
        value={adminUserRoleFilter}
        onChange={(event) =>
          setAdminUserRoleFilter(event.target.value)
        }
      >
        <option value="ALL">All Roles</option>
        <option value="CUSTOMER">Customers</option>
        <option value="PROVIDER">Providers</option>
        <option value="ADMIN">Administrators</option>
      </select>
    </div>

    <div className="admin-table-wrapper">
      <table className="admin-table">
        <thead>
          <tr>
            <th>ID</th>
            <th>Name</th>
            <th>Email</th>
            <th>Role</th>
            <th>Joined</th>
            <th>Action</th>
          </tr>
        </thead>

        <tbody>
          {filteredAdminUsers.map((user) => (
            <tr key={user.id}>
              <td>{user.id}</td>
              <td>{user.fullName}</td>
              <td>{user.email}</td>
              <td>
                <span className="admin-role">
                  {user.role}
                </span>
              </td>
              <td>
                {user.createdAt
                  ? new Date(user.createdAt).toLocaleDateString()
                  : "—"}
              </td>
              <td>
                <button
                  type="button"
                  className="admin-action-button"
                  onClick={() => setSelectedAdminUser(user)}
                >
                  View Details
                </button>
              </td>
            </tr>
          ))}
        </tbody>
      </table>

      {filteredAdminUsers.length === 0 && (
        <p className="admin-empty">
          No users match your search or selected role.
        </p>
      )}
    </div>

    {selectedAdminUser && (
      <div className="admin-user-details">
        <div className="admin-user-details-heading">
          <h3>User Details</h3>

          <button
            type="button"
            className="admin-action-button"
            onClick={() => setSelectedAdminUser(null)}
          >
            Close
          </button>
        </div>

        <div className="admin-user-details-grid">
          <div>
            <span>User ID</span>
            <strong>{selectedAdminUser.id}</strong>
          </div>

          <div>
            <span>Full Name</span>
            <strong>{selectedAdminUser.fullName}</strong>
          </div>

          <div>
            <span>Email Address</span>
            <strong>{selectedAdminUser.email}</strong>
          </div>

          <div>
            <span>Account Role</span>
            <strong>{selectedAdminUser.role}</strong>
          </div>

          <div>
            <span>Registration Date</span>
            <strong>
              {selectedAdminUser.createdAt
                ? new Date(
                    selectedAdminUser.createdAt
                  ).toLocaleString()
                : "Not available"}
            </strong>
          </div>
        </div>
      </div>
    )}
  </section>
)}


          {adminSection === "services" && (
            <section className="admin-panel">
              <h3>Service Listings ({adminServices.length})</h3>

              <div className="admin-table-wrapper">
                <table className="admin-table">
                  <thead>
                    <tr>
                      <th>ID</th>
                      <th>Service</th>
                      <th>Provider</th>
                      <th>Price</th>
                      <th>Status</th>
                      <th>Action</th>
                    </tr>
                  </thead>
                  <tbody>
                    {adminServices.map((service) => (
                      <tr key={service.id}>
                        <td>{service.id}</td>
                        <td>
                          <strong>{service.title}</strong>
                          <small>{service.category}</small>
                        </td>
                        <td>{service.providerName}</td>
                        <td>₹{Number(service.price).toLocaleString("en-IN")}</td>
                        <td>
                          <span className={`admin-service-status ${
                            service.active ? "active" : "inactive"
                          }`}>
                            {service.active ? "Active" : "Inactive"}
                          </span>
                        </td>
                        <td>
                          <button
                            type="button"
                            className="admin-action-button"
                            disabled={adminUpdatingServiceId === service.id}
                            onClick={() =>
                              handleAdminServiceStatus(service.id, !service.active)
                            }
                          >
                            {adminUpdatingServiceId === service.id
                              ? "Updating..."
                              : service.active
                                ? "Deactivate"
                                : "Activate"}
                          </button>
                        </td>
                      </tr>
                    ))}
                  </tbody>
                </table>
                {adminServices.length === 0 && <p>No services found.</p>}
              </div>
            </section>
          )}

          
{adminSection === "bookings" && (
  <section className="admin-panel">
    <div className="admin-users-heading">
      <div>
        <h3>Booking Management</h3>
        <p>
          Search and review bookings across the Skill Exchange platform.
        </p>
      </div>

      <span className="admin-user-count">
        {filteredAdminBookings.length} of {adminBookings.length} bookings
      </span>
    </div>

    <div className="admin-user-filters">
      <input
        type="text"
        placeholder="Search booking ID, customer, service or provider..."
        value={adminBookingSearch}
        onChange={(event) =>
          setAdminBookingSearch(event.target.value)
        }
      />

      <select
        value={adminBookingStatusFilter}
        onChange={(event) =>
          setAdminBookingStatusFilter(event.target.value)
        }
      >
        <option value="ALL">All Statuses</option>
        <option value="PENDING">Pending</option>
        <option value="ACCEPTED">Accepted</option>
        <option value="REJECTED">Rejected</option>
        <option value="CANCELLED">Cancelled</option>
        <option value="COMPLETED">Completed</option>
      </select>
    </div>

    <div className="admin-table-wrapper">
      <table className="admin-table">
        <thead>
          <tr>
            <th>Booking ID</th>
            <th>Customer</th>
            <th>Service</th>
            <th>Provider</th>
            <th>Price</th>
            <th>Status</th>
            <th>Date</th>
            <th>Action</th>
          </tr>
        </thead>

        <tbody>
          {filteredAdminBookings.map((booking) => (
            <tr key={booking.bookingId}>
              <td>#{booking.bookingId}</td>
              <td>{booking.customerName}</td>
              <td>{booking.serviceTitle}</td>
              <td>{booking.providerName}</td>

              <td>
                ₹{Number(booking.price).toLocaleString("en-IN")}
              </td>

              <td>
                <span
                  className={`booking-status status-${String(
                    booking.status
                  ).toLowerCase()}`}
                >
                  {booking.status}
                </span>
              </td>

              <td>
                {booking.createdAt
                  ? new Date(booking.createdAt).toLocaleDateString()
                  : "—"}
              </td>

              <td>
                <button
                  type="button"
                  className="admin-action-button"
                  onClick={() => setSelectedAdminBooking(booking)}
                >
                  View Details
                </button>
              </td>
            </tr>
          ))}
        </tbody>
      </table>

      {filteredAdminBookings.length === 0 && (
        <p className="admin-empty">
          No bookings match your search or selected status.
        </p>
      )}
    </div>

    {selectedAdminBooking && (
      <div className="admin-user-details">
        <div className="admin-user-details-heading">
          <h3>Booking Details</h3>

          <button
            type="button"
            className="admin-action-button"
            onClick={() => setSelectedAdminBooking(null)}
          >
            Close
          </button>
        </div>

        <div className="admin-user-details-grid">
          <div>
            <span>Booking ID</span>
            <strong>#{selectedAdminBooking.bookingId}</strong>
          </div>

          <div>
            <span>Booking Status</span>
            <strong>{selectedAdminBooking.status}</strong>
          </div>

          <div>
            <span>Customer</span>
            <strong>{selectedAdminBooking.customerName}</strong>
          </div>

          <div>
            <span>Service</span>
            <strong>{selectedAdminBooking.serviceTitle}</strong>
          </div>

          <div>
            <span>Provider</span>
            <strong>{selectedAdminBooking.providerName}</strong>
          </div>

          <div>
            <span>Booking Price</span>
            <strong>
              ₹{Number(selectedAdminBooking.price).toLocaleString("en-IN")}
            </strong>
          </div>

          <div>
            <span>Booking Date</span>
            <strong>
              {selectedAdminBooking.createdAt
                ? new Date(
                    selectedAdminBooking.createdAt
                  ).toLocaleString()
                : "Not available"}
            </strong>
          </div>
        </div>
      </div>
    )}
  </section>
)}

        </>
      )}
    </section>
  </main>
) : currentUser.role === "PROVIDER" ? (
  <main className="dashboard-page">
  <section className="dashboard-hero">
    <p className="dashboard-eyebrow">PROVIDER WORKSPACE</p>
    <h1>Welcome back, {currentUser.fullName}!</h1>
    <p>Manage your services and customer booking requests.</p>

    <button
      type="button"
      className="primary-button"
      onClick={() => setShowDashboard(false)}
    >
      Back to Marketplace
    </button>
  </section>

  <section className="dashboard-grid">
    <div className="dashboard-card">
      <span className="dashboard-card-icon">📅</span>
      <h2>Pending Requests</h2>
      <p>
        {providerBookings.filter(b => b.status === "PENDING").length}
        {" "}pending bookings
      </p>
    </div>

    <div className="dashboard-card">
      <span className="dashboard-card-icon">✅</span>
      <h2>Completed Bookings</h2>
      <p>
        {providerBookings.filter(b => b.status === "COMPLETED").length}
        {" "}completed bookings
      </p>
    </div>

    <div className="dashboard-card">
      <span className="dashboard-card-icon">👤</span>
      <h2>My Profile</h2>
      <p>
        <strong>Name:</strong> {currentUser.fullName}
        <br />
        <strong>Email:</strong> {currentUser.email}
        <br />
        <strong>Role:</strong> {currentUser.role}
      </p>
    </div>
  </section>

  <section className="bookings-section">
    <div className="bookings-heading">
      <div>
        <p className="dashboard-eyebrow">CUSTOMER ACTIVITY</p>
        <h2>Booking Requests</h2>
        <p>Manage bookings received from customers.</p>
      </div>

      <button
        type="button"
        className="login-button"
        onClick={fetchProviderBookings}
      >
        Refresh
      </button>
    </div>

    {providerActionMessage && (
      <p className="booking-action-message" role="status">
        {providerActionMessage}
      </p>
    )}

    {providerBookingsLoading && (
      <p>Loading booking requests...</p>
    )}

    {providerBookingsError && (
      <p className="auth-error" role="alert">
        {providerBookingsError}
      </p>
    )}

    {!providerBookingsLoading &&
      !providerBookingsError &&
      providerBookings.length === 0 && (
        <div className="bookings-empty">
          <h3>No booking requests yet</h3>
          <p>New customer requests will appear here.</p>
        </div>
      )}

    {!providerBookingsLoading && providerBookings.length > 0 && (
      <div className="bookings-list">
        {providerBookings.map(booking => (
          <article
            className="booking-item"
            key={booking.bookingId}
          >
            <div className="booking-item-main">
              <h3>{booking.serviceTitle}</h3>
              <p>Category: {booking.category}</p>
              <p>
                Booked on:{" "}
                {booking.createdAt
                  ? new Date(booking.createdAt).toLocaleDateString()
                  : "Not available"}
              </p>
            </div>

            <div className="booking-item-details">
              <strong>
                ₹{Number(booking.price).toLocaleString("en-IN")}
              </strong>

              <span className={`booking-status status-${String(
                booking.status
              ).toLowerCase()}`}>
                {booking.status}
              </span>

              {booking.status === "PENDING" && (
                <>
                  <button
                    type="button"
                    className="review-button"
                    disabled={processingBookingId === booking.bookingId}
                    onClick={() =>
                      handleProviderBookingAction(
                        booking.bookingId,
                        "accept"
                      )
                    }
                  >
                    Accept
                  </button>

                  <button
                    type="button"
                    className="cancel-booking-button"
                    disabled={processingBookingId === booking.bookingId}
                    onClick={() =>
                      handleProviderBookingAction(
                        booking.bookingId,
                        "reject"
                      )
                    }
                  >
                    Reject
                  </button>
                </>
              )}

              {booking.status === "ACCEPTED" && (
                <button
                  type="button"
                  className="review-button"
                  disabled={processingBookingId === booking.bookingId}
                  onClick={() =>
                    handleProviderBookingAction(
                      booking.bookingId,
                      "complete"
                    )
                  }
                >
                  Mark Completed
                </button>
              )}
            </div>
          </article>
        ))}
      </div>
    )}
  </section>
  {/* My Services */}
<section className="dashboard-section">
  <div className="section-header">
    <h2>My Services</h2>
    <button
      className="secondary-button"
      onClick={fetchProviderServices}
      disabled={providerServicesLoading}
    >
      {providerServicesLoading ? "Refreshing..." : "Refresh"}
    </button>
  </div>

  {providerServicesError && (
    <p className="error-message">{providerServicesError}</p>
  )}

  {serviceActionMessage && (
    <p className="success-message">{serviceActionMessage}</p>
  )}
  {/* Create Service Form */}
<div className="create-service-form">
  <h3>Add a New Service</h3>

  {createServiceError && (
    <p className="error-message">{createServiceError}</p>
  )}

  <form onSubmit={handleCreateService}>
    <input
      type="text"
      placeholder="Service Title"
      value={newService.title}
      onChange={(e) =>
        setNewService({ ...newService, title: e.target.value })
      }
      required
    />

    <textarea
      placeholder="Service Description"
      value={newService.description}
      onChange={(e) =>
        setNewService({ ...newService, description: e.target.value })
      }
      required
    />

    <input
      type="text"
      placeholder="Category (e.g. Education, Technology)"
      value={newService.category}
      onChange={(e) =>
        setNewService({ ...newService, category: e.target.value })
      }
      required
    />

    <input
      type="number"
      placeholder="Price in ₹"
      min="1"
      step="0.01"
      value={newService.price}
      onChange={(e) =>
        setNewService({ ...newService, price: e.target.value })
      }
      required
    />

    <button
      type="submit"
      className="login-button"
      disabled={creatingService}
    >
      {creatingService ? "Creating..." : "Create Service"}
    </button>
  </form>
</div>
  {providerServicesLoading ? (
    <p>Loading your services...</p>
  ) : providerServices.length === 0 ? (
    <p>You haven't created any services yet.</p>
  ) : (
    <div className="services-grid">
      {providerServices.map((service) => (
        <div className="service-card" key={service.id}>
          <h3>{service.title}</h3>
          <p>{service.description}</p>
          <p><strong>Category:</strong> {service.category}</p>
          <p><strong>Price:</strong> ₹{service.price}</p>
          <p>
            <strong>Status:</strong>{" "}
            {service.active ? "Active" : "Inactive"}
          </p>
          <div className="service-actions">
                  {service.active ? (
            <button
              type="button"
              className="secondary-button"
              onClick={() => handleDeactivateService(service.id)}
            >
              Deactivate
            </button>
          ) : (
            <button
              type="button"
              className="secondary-button"
              onClick={() => handleReactivateService(service.id)}
            >
              Reactivate
            </button>
          )}
          <button
  type="button"
  className="secondary-button"
  onClick={() => {
    setEditingServiceId(service.id);
    setEditService({
      title: service.title,
      description: service.description,
      category: service.category,
      price: service.price,
    });
  }}
>
  Edit
</button>
</div>
{editingServiceId === service.id && (
 <form className="edit-service-form" onSubmit={handleUpdateService}>
    <h4>Edit Service</h4>

    <input
      type="text"
      value={editService.title}
      onChange={(e) =>
        setEditService({ ...editService, title: e.target.value })
      }
      placeholder="Service Title"
      required
    />

    <textarea
      value={editService.description}
      onChange={(e) =>
        setEditService({ ...editService, description: e.target.value })
      }
      placeholder="Description"
      required
    />

    <input
      type="text"
      value={editService.category}
      onChange={(e) =>
        setEditService({ ...editService, category: e.target.value })
      }
      placeholder="Category"
      required
    />

    <input
      type="number"
      min="1"
      step="0.01"
      value={editService.price}
      onChange={(e) =>
        setEditService({ ...editService, price: e.target.value })
      }
      placeholder="Price"
      required
    />

    <button type="submit" disabled={updatingService}>
      {updatingService ? "Updating..." : "Save Changes"}
    </button>

    <button
      type="button"
      onClick={() => setEditingServiceId(null)}
    >
      Cancel
    </button>
  </form>
  )}
        </div>
      ))}
    </div>
  )}
</section>
</main>
    ) : (
        <main className="dashboard-page">
          <section className="dashboard-hero">
            <p className="dashboard-eyebrow">YOUR SKILL EXCHANGE SPACE</p>
            <h1>Welcome back, {currentUser.fullName}!</h1>
            <p>
              Manage your learning journey, explore new skills, and keep track
              of your activities.
            </p>

            <button
              type="button"
              className="primary-button"
              onClick={() => setShowDashboard(false)}
            >
              Back to Marketplace
            </button>
          </section>

          <section className="dashboard-grid">
            <button
              type="button"
              className="dashboard-card"
              onClick={() => {
                setShowDashboard(false);
                setTimeout(() => {
                  document.getElementById("services")?.scrollIntoView({
                    behavior: "smooth",
                  });
                }, 100);
              }}
            >
              <span className="dashboard-card-icon">🔎</span>
              <h2>Browse Services</h2>
              <p>Discover services and skills offered by the community.</p>
            </button>
            <button
              type="button"
              className="dashboard-card"
              onClick={() => {
                setShowBookings(true);
                fetchMyBookings();
              }}
            >
              <span className="dashboard-card-icon">📅</span>
              <h2>My Bookings</h2>
              <p>
                View your bookings, providers, prices, and booking statuses.
              </p>
            </button>

            <div className="dashboard-card">
              <span className="dashboard-card-icon">👤</span>
              <h2>My Profile</h2>
              <p>
                <strong>Name:</strong> {currentUser.fullName}
                <br />
                <strong>Email:</strong> {currentUser.email}
                <br />
                <strong>Role:</strong> {currentUser.role}
              </p>
            </div>
          </section>
          {showBookings && (
            <section className="bookings-section">
              <div className="bookings-heading">
                <div>
                  <p className="dashboard-eyebrow">YOUR ACTIVITY</p>
                  <h2>My Bookings</h2>
                  <p>Track the status of your service bookings.</p>
                </div>

                <button
                  type="button"
                  className="login-button"
                  onClick={() => setShowBookings(false)}
                >
                  Close
                </button>
              </div>
              {bookingActionMessage && (
                <p className="booking-action-message" role="status">
                  {bookingActionMessage}
                </p>
              )}

              {bookingsLoading && (
                <p className="bookings-message">Loading your bookings...</p>
              )}

              {bookingsError && (
                <p className="auth-error" role="alert">
                  {bookingsError}
                </p>
              )}

              {!bookingsLoading && !bookingsError && bookings.length === 0 && (
                <div className="bookings-empty">
                  <h3>No bookings yet</h3>
                  <p>Browse available services to get started.</p>
                </div>
              )}

              {!bookingsLoading && bookings.length > 0 && (
                <div className="bookings-list">
                  {bookings.map((booking) => (
                    <article className="booking-item" key={booking.bookingId}>
                      <div className="booking-item-main">
                        <h3>{booking.serviceTitle}</h3>
                        <p>Provider: {booking.providerName}</p>
                        <p>Category: {booking.category}</p>
                        <p>
                          Booked on:{" "}
                          {booking.createdAt
                            ? new Date(booking.createdAt).toLocaleDateString()
                            : "Not available"}
                        </p>
                      </div>

                      <div className="booking-item-details">
                        <strong>
                          ₹{Number(booking.price).toLocaleString("en-IN")}
                        </strong>

                        <span
                          className={`booking-status status-${String(
                            booking.status,
                          ).toLowerCase()}`}
                        >
                          {booking.status}
                        </span>

                        {booking.status === "PENDING" && (
                          <button
                            type="button"
                            className="cancel-booking-button"
                            disabled={cancellingBookingId === booking.bookingId}
                            onClick={() =>
                              handleCancelBooking(booking.bookingId)
                            }
                          >
                            {cancellingBookingId === booking.bookingId
                              ? "Cancelling..."
                              : "Cancel Booking"}
                          </button>
                        )}

                        {booking.status === "COMPLETED" && (
                            booking.reviewed ? (
                              <span className="booking-status status-completed">
                                REVIEWED
                              </span>
                            ) : (
                              <button
                                type="button"
                                className="review-button"
                                onClick={() => {
                                  setReviewingBookingId(booking.bookingId);
                                  setReviewRating(5);
                                  setReviewComment("");
                                  setReviewError("");
                                  setReviewMessage("");
                                }}
                              >
                                Leave Review
                              </button>
                            )
                          )}
                     {reviewingBookingId === booking.bookingId && !booking.reviewed && (
                          <div className="review-form">
                            <h4>Rate this service</h4>

                            <label htmlFor={`rating-${booking.bookingId}`}>
                              Rating
                            </label>

                            <select
                              id={`rating-${booking.bookingId}`}
                              value={reviewRating}
                              onChange={(event) =>
                                setReviewRating(Number(event.target.value))
                              }
                            >
                              <option value={5}>5 - Excellent</option>
                              <option value={4}>4 - Very Good</option>
                              <option value={3}>3 - Good</option>
                              <option value={2}>2 - Fair</option>
                              <option value={1}>1 - Poor</option>
                            </select>

                            <label htmlFor={`comment-${booking.bookingId}`}>
                              Your Comment
                            </label>

                            <textarea
                              id={`comment-${booking.bookingId}`}
                              value={reviewComment}
                              onChange={(event) =>
                                setReviewComment(event.target.value)
                              }
                              placeholder="Share your experience..."
                              rows={3}
                            />

                            {reviewError && (
                              <p className="auth-error">{reviewError}</p>
                            )}

                            <button
                              type="button"
                              className="review-button"
                              disabled={reviewLoading}
                              onClick={() =>
                                handleSubmitReview(booking.bookingId)
                              }
                            >
                              {reviewLoading
                                ? "Submitting..."
                                : "Submit Review"}
                            </button>

                            <button
                              type="button"
                              className="login-button"
                              onClick={() => setReviewingBookingId(null)}
                            >
                              Close
                            </button>
                          </div>
                        )}
                      </div>
                    </article>
                  ))}
                </div>
              )}
            </section>
          )}
       </main>
        ) ) : (
        <main>
          <section className="hero" id="home">
            <div className="hero-content">
              <div className="eyebrow">
                <span className="eyebrow-dot"></span>
                YOUR SKILLS. YOUR COMMUNITY.
              </div>

              <h1>
                Great skills.
                <br />
                <span>Real connections.</span>
              </h1>

              <p className="hero-description">
                Discover talented people, learn something new, and share what
                you know. Your next opportunity starts here.
              </p>

              <div className="hero-actions">
                <button
                  className="primary-button hero-button"
                  onClick={() =>
                    document
                      .getElementById("services")
                      ?.scrollIntoView({ behavior: "smooth" })
                  }
                >
                  Explore Services <span>→</span>
                </button>
                <button
                  className="secondary-button hero-button"
                  onClick={() => setShowRegister(true)}
                >
                  Become a Provider
                </button>
              </div>

              <div className="hero-stats">
                <div>
                  <strong>Learn</strong>
                  <span>New skills</span>
                </div>
                <div className="stat-divider"></div>
                <div>
                  <strong>Share</strong>
                  <span>Your expertise</span>
                </div>
                <div className="stat-divider"></div>
                <div>
                  <strong>Grow</strong>
                  <span>Together</span>
                </div>
              </div>
            </div>

            <div className="hero-visual">
              <div className="visual-glow"></div>

              <div className="floating-card card-top">
                <span className="floating-icon">✨</span>
                <div>
                  <strong>Learn something new</strong>
                  <span>One skill at a time</span>
                </div>
              </div>

              <div className="hero-art">
                <div className="art-circle circle-one"></div>
                <div className="art-circle circle-two"></div>
                <div className="art-person">🧑‍💻</div>
                <div className="art-label label-one">💡 Share knowledge</div>
                <div className="art-label label-two">🤝 Build connections</div>
                <div className="art-label label-three">📈 Grow together</div>
              </div>

              <div className="floating-card card-bottom">
                <span className="floating-icon">⭐</span>
                <div>
                  <strong>Skills that matter</strong>
                  <span>Learn from real people</span>
                </div>
              </div>
            </div>
          </section>

          <section className="services-section" id="services">
            <div className="section-heading">
              <div>
                <div className="eyebrow">FIND YOUR NEXT SKILL</div>
                <h2>Explore popular services</h2>
                <p>Find the right expertise to help you reach your goals.</p>
              </div>

              <span className="service-count">
                {filteredServices.length} services
              </span>
            </div>

            <div className="search-panel">
              <span className="search-icon">⌕</span>
              <input
                type="text"
                placeholder="Search skills, services or providers..."
                value={search}
                onChange={(event) => setSearch(event.target.value)}
                aria-label="Search services"
              />
              {search && (
                <button className="clear-search"onClick={() => {
                                                                  setSearch("");
                                                                  setSelectedCategory("All");
                                                                  setSortOrder("");
                                                                  setCurrentPage(0);
                                                                }}>
                  Clear
                </button>
              )}
            </div>

            <div className="category-list">
              {categories.map((category) => (
                <button
                  key={category}
                  className={`category-chip ${
                    selectedCategory === category ? "selected" : ""
                  }`}
                  onClick={() => setSelectedCategory(category)}
                >
                  {category}
                </button>
              ))}
            </div>
            <div className="service-sorting">
                  <label htmlFor="service-sort">Sort by price:</label>

                  <select
                    id="service-sort"
                    value={sortOrder}
                    onChange={(event) => {
                      setSortOrder(event.target.value);
                      setCurrentPage(0);
                    }}
                  >
                    <option value="">Default</option>
                    <option value="priceAsc">Price: Low to High</option>
                    <option value="priceDesc">Price: High to Low</option>
                    <option value="ratingDesc">Highest Rated</option>
                    <option value="ratingAsc">Lowest Rated</option>
                  </select>
              </div>
            {loadingServices ? (
              <div className="services-message">
                <p>Loading services...</p>
              </div>
            ) : servicesError ? (
              <div className="services-message">
                <p>{servicesError}</p>
                <button
                  className="primary-button"
                  onClick={() => window.location.reload()}
                >
                  Retry
                </button>
              </div>
            ) : (
              <>
                {loadingServices ? (
                  <div className="services-message">
                    <p>Loading services...</p>
                  </div>
                ) : servicesError ? (
                  <div className="services-message">
                    <p>{servicesError}</p>
                    <button
                      className="primary-button"
                      onClick={() => window.location.reload()}
                    >
                      Retry
                    </button>
                  </div>
                ) : (
                  <>
                      
                    <div className="service-grid">

                      {filteredServices.map((service) => (
                        <article className="service-card" key={service.id}>
                          <div
                            className={`service-icon service-icon-${service.id}`}
                          >
                            {service.icon}
                          </div>

                          <div className="service-category">
                            {service.category}
                          </div>

                          <h3>{service.title}</h3>

                          <p className="service-description">
                            {service.description}
                          </p>

                          <div className="service-rating">
                            <span className="star">★</span>
                            <strong>{service.rating.toFixed(1)}</strong>
                            <span>({service.reviews} reviews)</span>
                          </div>

                          <div className="service-provider">
                              <div className="provider-avatar">
                                {service.provider.charAt(0)}
                              </div>

                              <span>{service.provider}</span>

                              <button
                                type="button"
                                className="view-provider-button"
                                onClick={() => {
                                  setSelectedProviderId(service.providerId);
                                  setShowProviderProfile(true);
                                  setShowServiceDetails(false);
                                  fetchProviderProfile(service.providerId);
                                }}
                              >
                                View Profile
                              </button>
                           </div>

                          <div className="service-footer">
                            <div className="service-price">
                              <strong>₹{service.price}</strong>
                              <span>/ session</span>
                            </div>

                            <button
                            type="button"
                            className="view-button"
                            onClick={() => {
                              if (!currentUser) {
                                setShowLogin(true);
                                setShowRegister(false);
                                setAuthError("");
                                setAuthMessage("");
                                return;
                              }

                              setSelectedService(service);
                              setShowServiceDetails(true);
                            }}
                          >
                            View details <span>→</span>
                          </button>
                        </div>
                        </article>
                      ))}
                    </div>
                      {totalPages > 1 && (
                          <div className="pagination">
                            <button
                              type="button"
                              disabled={currentPage === 0}
                              onClick={() => setCurrentPage((prev) => prev - 1)}
                            >
                              Previous
                            </button>

                            <span>
                              Page {currentPage + 1} of {totalPages}
                            </span>

                            <button
                              type="button"
                              disabled={currentPage >= totalPages - 1}
                              onClick={() => setCurrentPage((prev) => prev + 1)}
                            >
                              Next
                            </button>
                          </div>
                        )}
                                            {filteredServices.length === 0 && (
                      <div className="empty-state">
                        <span>🔎</span>
                        <h3>No services found</h3>
                        <p>
                          Try another search or select a different category.
                        </p>

                        <button
                          className="primary-button"
                          onClick={() => {
                            setSearch("");
                            setSelectedCategory("All");
                          }}
                        >
                          Clear filters
                        </button>
                      </div>
                    )}
                  </>
                )}
              </>
            )}
          </section>

          <section className="how-section" id="how-it-works">
            <div className="eyebrow">SIMPLE BY DESIGN</div>
            <h2>Your next skill is three steps away.</h2>

            <div className="steps-grid">
              <article className="step-card">
                <span className="step-number">01</span>
                <div className="step-icon">🔍</div>
                <h3>Discover</h3>
                <p>Explore services and find the expertise you need.</p>
              </article>

              <article className="step-card">
                <span className="step-number">02</span>
                <div className="step-icon">🤝</div>
                <h3>Connect</h3>
                <p>Book a service and connect with a skilled provider.</p>
              </article>

              <article className="step-card">
                <span className="step-number">03</span>
                <div className="step-icon">🌱</div>
                <h3>Grow</h3>
                <p>Learn, share your knowledge and build your skills.</p>
              </article>
            </div>
          </section>

          <section className="cta-section">
            <div>
              <div className="eyebrow">READY TO GET STARTED?</div>
              <h2>Your skills can take you places.</h2>
              <p>Join the community and start your next chapter.</p>
            </div>
            <button
              className="cta-button"
              onClick={() => setShowRegister(true)}
            >
              Join Skill Exchange <span>→</span>
            </button>
          </section>
        </main>
      )}

      <footer className="footer">
        <a className="brand footer-brand" href="#home">
          <span className="brand-icon">S</span>
          <span>
            Skill<span className="brand-highlight">Exchange</span>
          </span>
        </a>
        <p>Share skills. Build connections. Grow together.</p>
        <span>© {new Date().getFullYear()} Skill Exchange</span>
      </footer>

      {(showLogin || showRegister) && (
        <div
          className="modal-backdrop"
          onClick={() => {
            setShowLogin(false);
            setShowRegister(false);
          }}
        >
          <div
            className="auth-modal"
            onClick={(event) => event.stopPropagation()}
          >
            <button
              className="modal-close"
              onClick={() => {
                setShowLogin(false);
                setShowRegister(false);
              }}
              aria-label="Close dialog"
            >
              ×
            </button>

            <div className="brand modal-brand">
              <span className="brand-icon">S</span>
              <span>
                Skill<span className="brand-highlight">Exchange</span>
              </span>
            </div>

            <h2>{showLogin ? "Welcome back!" : "Join our community"}</h2>
            <p>
              {showLogin
                ? "Log in to continue your skill journey."
                : "Create an account to learn or share skills."}
            </p>

            <div className="modal-notice">
              {showLogin
                ? "Sign in to access your Skill Exchange account."
                : "Create your account to start learning and sharing skills."}
            </div>

            <form onSubmit={handleAuthSubmit} className="auth-form">
              {!showLogin && (
                <div className="form-group">
                  <label htmlFor="fullName">Full Name</label>
                  <input
                    id="fullName"
                    type="text"
                    placeholder="Enter your full name"
                    value={fullName}
                    onChange={(event) => setFullName(event.target.value)}
                    required
                  />
                </div>
              )}
              {!showLogin && (
              <div className="form-group">
                <label htmlFor="role">Account Type</label>
                <select
                  id="role"
                  value={role}
                  onChange={(event) => setRole(event.target.value)}
                  required
                >
                  <option value="CUSTOMER">Customer – I want to learn skills</option>
                  <option value="PROVIDER">Service Provider – I want to teach skills</option>
                </select>
              </div>
            )}
              <div className="form-group">
                <label htmlFor="email">Email Address</label>
                <input
                  id="email"
                  type="email"
                  placeholder="Enter your email"
                  value={email}
                  onChange={(event) => setEmail(event.target.value)}
                  required
                />
              </div>

              <div className="form-group">
                <label htmlFor="password">Password</label>
                <input
                  id="password"
                  type="password"
                  placeholder="Enter your password"
                  value={password}
                  onChange={(event) => setPassword(event.target.value)}
                  required
                  minLength={8}
                />
              </div>

              {authError && (
                <p className="auth-error" role="alert">
                  {authError}
                </p>
              )}

              {authMessage && (
                <p className="auth-success" role="status">
                  {authMessage}
                </p>
              )}

              <button
                type="submit"
                className="primary-button modal-main-button"
                disabled={authLoading}
              >
                {authLoading
                  ? "Please wait..."
                  : showLogin
                    ? "Log In"
                    : "Create Account"}
              </button>
            </form>

            <button
              type="button"
              className="modal-switch"
              onClick={() => {
                setShowLogin(!showLogin);
                setShowRegister(!showRegister);
                setAuthError("");
                setAuthMessage("");
              }}
            >
              {showLogin
                ? "New here? Create an account"
                : "Already have an account? Log in"}
            </button>
          </div>
        </div>
      )}
    </div>

    
{showServiceDetails && selectedService && (
  <div
    className="modal-backdrop"
    onClick={() => setShowServiceDetails(false)}
  >
    <div
      className="auth-modal service-details-modal"
      onClick={(event) => event.stopPropagation()}
    >
      <button
        type="button"
        className="modal-close"
        onClick={() => setShowServiceDetails(false)}
      >
        ×
      </button>

      <div className="brand modal-brand">
        <span className="brand-icon">S</span>
        <span>
          Skill<span className="brand-highlight">Exchange</span>
        </span>
      </div>

      <h2>{selectedService.title}</h2>

      <p>{selectedService.description}</p>

      <p>
        <strong>Category:</strong> {selectedService.category}
      </p>

      <p>
        <strong>Provider:</strong> {selectedService.provider}
      </p>

      <p>
        <strong>Price:</strong> ₹{selectedService.price} / session
      </p>

      <p>
        <strong>Rating:</strong> ★ {Number(selectedService.rating || 0).toFixed(1)}
      </p>

      {currentUser?.role === "CUSTOMER" && (
        <button
          type="button"
          className="primary-button modal-main-button"
          onClick={() => handleBookService(selectedService.id)}
          disabled={bookingSubmitting}
        >
          {bookingSubmitting ? "Booking..." : "Book This Service"}
        </button>
      )}

      {currentUser?.role === "PROVIDER" && (
        <p>You're logged in as a service provider.</p>
      )}
    </div>
  </div>
)}

</>
);
}
export default App;
