import React, { useState, useEffect } from "react";
import {
  Car,
  Users,
  Calendar,
  CreditCard,
  Plus,
  Edit2,
  Trash2,
  Check,
  X,
  ChevronRight,
  Search,
  Filter,
  RefreshCw,
} from "lucide-react";

// ============================================
// CONFIG - Zmień na swój adres API
// ============================================
const API_BASE = "http://localhost:8080/api";

// ============================================
// API Service
// ============================================
const api = {
  // Cars
  getCars: () => fetch(`${API_BASE}/cars`).then((r) => r.json()),
  getAvailableCars: () =>
    fetch(`${API_BASE}/cars/available`).then((r) => r.json()),
  getCar: (id) => fetch(`${API_BASE}/cars/${id}`).then((r) => r.json()),
  createCar: (data) =>
    fetch(`${API_BASE}/cars`, {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify(data),
    }).then((r) => r.json()),
  updateCar: (id, data) =>
    fetch(`${API_BASE}/cars/${id}`, {
      method: "PUT",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify(data),
    }).then((r) => r.json()),
  deleteCar: (id) => fetch(`${API_BASE}/cars/${id}`, { method: "DELETE" }),

  // Customers
  getCustomers: () => fetch(`${API_BASE}/customers`).then((r) => r.json()),
  getCustomer: (id) =>
    fetch(`${API_BASE}/customers/${id}`).then((r) => r.json()),
  createCustomer: (data) =>
    fetch(`${API_BASE}/customers`, {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify(data),
    }).then((r) => r.json()),
  updateCustomer: (id, data) =>
    fetch(`${API_BASE}/customers/${id}`, {
      method: "PUT",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify(data),
    }).then((r) => r.json()),
  deleteCustomer: (id) =>
    fetch(`${API_BASE}/customers/${id}`, { method: "DELETE" }),

  // Reservations
  getReservations: () =>
    fetch(`${API_BASE}/reservations`).then((r) => r.json()),
  getReservation: (id) =>
    fetch(`${API_BASE}/reservations/${id}`).then((r) => r.json()),
  createReservation: (data) =>
    fetch(`${API_BASE}/reservations`, {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify(data),
    }).then((r) => r.json()),
  updateReservationStatus: (id, status) =>
    fetch(`${API_BASE}/reservations/${id}/status?status=${status}`, {
      method: "PUT",
    }).then((r) => r.json()),
  deleteReservation: (id) =>
    fetch(`${API_BASE}/reservations/${id}`, { method: "DELETE" }),

  // Payments
  getPayments: () => fetch(`${API_BASE}/payments`).then((r) => r.json()),
  createPayment: (data) =>
    fetch(`${API_BASE}/payments`, {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify(data),
    }).then((r) => r.json()),
  processPayment: (id) =>
    fetch(`${API_BASE}/payments/${id}/process`, { method: "POST" }).then((r) =>
      r.json()
    ),
};

// ============================================
// Status Badge Component
// ============================================
const StatusBadge = ({ status, type = "default" }) => {
  const colors = {
    // Car statuses
    AVAILABLE: "bg-emerald-500/20 text-emerald-400 border-emerald-500/30",
    RENTED: "bg-amber-500/20 text-amber-400 border-amber-500/30",
    MAINTENANCE: "bg-red-500/20 text-red-400 border-red-500/30",
    // Reservation statuses
    PENDING: "bg-yellow-500/20 text-yellow-400 border-yellow-500/30",
    CONFIRMED: "bg-blue-500/20 text-blue-400 border-blue-500/30",
    ACTIVE: "bg-emerald-500/20 text-emerald-400 border-emerald-500/30",
    COMPLETED: "bg-slate-500/20 text-slate-400 border-slate-500/30",
    CANCELLED: "bg-red-500/20 text-red-400 border-red-500/30",
    // Payment statuses
    FAILED: "bg-red-500/20 text-red-400 border-red-500/30",
  };

  return (
    <span
      className={`px-3 py-1 text-xs font-bold uppercase tracking-wider border rounded ${
        colors[status] || "bg-slate-500/20 text-slate-400 border-slate-500/30"
      }`}
    >
      {status}
    </span>
  );
};

// ============================================
// Modal Component
// ============================================
const Modal = ({ isOpen, onClose, title, children }) => {
  if (!isOpen) return null;

  return (
    <div className="fixed inset-0 z-50 flex items-center justify-center">
      <div
        className="absolute inset-0 bg-black/70 backdrop-blur-sm"
        onClick={onClose}
      />
      <div className="relative bg-slate-900 border border-slate-700 rounded-lg shadow-2xl w-full max-w-lg mx-4 max-h-[90vh] overflow-y-auto">
        <div className="flex items-center justify-between p-4 border-b border-slate-700">
          <h3 className="text-lg font-bold text-white">{title}</h3>
          <button
            onClick={onClose}
            className="p-1 hover:bg-slate-800 rounded transition-colors"
          >
            <X className="w-5 h-5 text-slate-400" />
          </button>
        </div>
        <div className="p-4">{children}</div>
      </div>
    </div>
  );
};

// ============================================
// Cars Section
// ============================================
const CarsSection = () => {
  const [cars, setCars] = useState([]);
  const [loading, setLoading] = useState(true);
  const [modalOpen, setModalOpen] = useState(false);
  const [editingCar, setEditingCar] = useState(null);
  const [searchTerm, setSearchTerm] = useState("");

  const [formData, setFormData] = useState({
    brand: "",
    model: "",
    productionYear: "",
    registrationNumber: "",
    dailyPrice: "",
    status: "AVAILABLE",
    category: "",
  });

  useEffect(() => {
    loadCars();
  }, []);

  const loadCars = async () => {
    setLoading(true);
    try {
      const data = await api.getCars();
      setCars(Array.isArray(data) ? data : []);
    } catch (e) {
      console.error("Error loading cars:", e);
      setCars([]);
    }
    setLoading(false);
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    try {
      if (editingCar) {
        await api.updateCar(editingCar.id, formData);
      } else {
        await api.createCar(formData);
      }
      setModalOpen(false);
      setEditingCar(null);
      resetForm();
      loadCars();
    } catch (e) {
      console.error("Error saving car:", e);
    }
  };

  const handleEdit = (car) => {
    setEditingCar(car);
    setFormData({
      brand: car.brand,
      model: car.model,
      productionYear: car.productionYear,
      registrationNumber: car.registrationNumber,
      dailyPrice: car.dailyPrice,
      status: car.status,
      category: car.category || "",
    });
    setModalOpen(true);
  };

  const handleDelete = async (id) => {
    if (window.confirm("Czy na pewno chcesz usunąć ten samochód?")) {
      await api.deleteCar(id);
      loadCars();
    }
  };

  const resetForm = () => {
    setFormData({
      brand: "",
      model: "",
      productionYear: "",
      registrationNumber: "",
      dailyPrice: "",
      status: "AVAILABLE",
      category: "",
    });
  };

  const filteredCars = cars.filter(
    (car) =>
      car.brand?.toLowerCase().includes(searchTerm.toLowerCase()) ||
      car.model?.toLowerCase().includes(searchTerm.toLowerCase()) ||
      car.registrationNumber?.toLowerCase().includes(searchTerm.toLowerCase())
  );

  return (
    <div className="space-y-6">
      {/* Header */}
      <div className="flex flex-col sm:flex-row gap-4 justify-between items-start sm:items-center">
        <div className="relative flex-1 max-w-md">
          <Search className="absolute left-3 top-1/2 -translate-y-1/2 w-4 h-4 text-slate-500" />
          <input
            type="text"
            placeholder="Szukaj po marce, modelu lub rejestracji..."
            value={searchTerm}
            onChange={(e) => setSearchTerm(e.target.value)}
            className="w-full pl-10 pr-4 py-2 bg-slate-800/50 border border-slate-700 rounded-lg text-white placeholder-slate-500 focus:outline-none focus:border-amber-500/50 transition-colors"
          />
        </div>
        <div className="flex gap-2">
          <button
            onClick={loadCars}
            className="p-2 bg-slate-800 hover:bg-slate-700 border border-slate-700 rounded-lg transition-colors"
          >
            <RefreshCw className="w-5 h-5 text-slate-400" />
          </button>
          <button
            onClick={() => {
              resetForm();
              setEditingCar(null);
              setModalOpen(true);
            }}
            className="flex items-center gap-2 px-4 py-2 bg-amber-500 hover:bg-amber-400 text-black font-bold rounded-lg transition-colors"
          >
            <Plus className="w-5 h-5" />
            Dodaj samochód
          </button>
        </div>
      </div>

      {/* Table */}
      {loading ? (
        <div className="text-center py-12 text-slate-400">Ładowanie...</div>
      ) : (
        <div className="overflow-x-auto">
          <table className="w-full">
            <thead>
              <tr className="border-b border-slate-700">
                <th className="text-left py-3 px-4 text-xs font-bold uppercase tracking-wider text-slate-500">
                  Marka / Model
                </th>
                <th className="text-left py-3 px-4 text-xs font-bold uppercase tracking-wider text-slate-500">
                  Rok
                </th>
                <th className="text-left py-3 px-4 text-xs font-bold uppercase tracking-wider text-slate-500">
                  Rejestracja
                </th>
                <th className="text-left py-3 px-4 text-xs font-bold uppercase tracking-wider text-slate-500">
                  Cena/dzień
                </th>
                <th className="text-left py-3 px-4 text-xs font-bold uppercase tracking-wider text-slate-500">
                  Status
                </th>
                <th className="text-right py-3 px-4 text-xs font-bold uppercase tracking-wider text-slate-500">
                  Akcje
                </th>
              </tr>
            </thead>
            <tbody>
              {filteredCars.map((car) => (
                <tr
                  key={car.id}
                  className="border-b border-slate-800 hover:bg-slate-800/30 transition-colors"
                >
                  <td className="py-4 px-4">
                    <div className="font-semibold text-white">{car.brand}</div>
                    <div className="text-sm text-slate-400">{car.model}</div>
                  </td>
                  <td className="py-4 px-4 text-slate-300">
                    {car.productionYear}
                  </td>
                  <td className="py-4 px-4">
                    <code className="px-2 py-1 bg-slate-800 rounded text-amber-400 text-sm font-mono">
                      {car.registrationNumber}
                    </code>
                  </td>
                  <td className="py-4 px-4 text-white font-semibold">
                    {car.dailyPrice} PLN
                  </td>
                  <td className="py-4 px-4">
                    <StatusBadge status={car.status} />
                  </td>
                  <td className="py-4 px-4">
                    <div className="flex justify-end gap-2">
                      <button
                        onClick={() => handleEdit(car)}
                        className="p-2 hover:bg-slate-700 rounded transition-colors"
                      >
                        <Edit2 className="w-4 h-4 text-slate-400" />
                      </button>
                      <button
                        onClick={() => handleDelete(car.id)}
                        className="p-2 hover:bg-red-500/20 rounded transition-colors"
                      >
                        <Trash2 className="w-4 h-4 text-red-400" />
                      </button>
                    </div>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
          {filteredCars.length === 0 && (
            <div className="text-center py-12 text-slate-500">
              Brak samochodów do wyświetlenia
            </div>
          )}
        </div>
      )}

      {/* Modal */}
      <Modal
        isOpen={modalOpen}
        onClose={() => setModalOpen(false)}
        title={editingCar ? "Edytuj samochód" : "Dodaj samochód"}
      >
        <form onSubmit={handleSubmit} className="space-y-4">
          <div className="grid grid-cols-2 gap-4">
            <div>
              <label className="block text-sm font-medium text-slate-400 mb-1">
                Marka
              </label>
              <input
                type="text"
                required
                value={formData.brand}
                onChange={(e) =>
                  setFormData({ ...formData, brand: e.target.value })
                }
                className="w-full px-3 py-2 bg-slate-800 border border-slate-700 rounded-lg text-white focus:outline-none focus:border-amber-500/50"
              />
            </div>
            <div>
              <label className="block text-sm font-medium text-slate-400 mb-1">
                Model
              </label>
              <input
                type="text"
                required
                value={formData.model}
                onChange={(e) =>
                  setFormData({ ...formData, model: e.target.value })
                }
                className="w-full px-3 py-2 bg-slate-800 border border-slate-700 rounded-lg text-white focus:outline-none focus:border-amber-500/50"
              />
            </div>
          </div>
          <div className="grid grid-cols-2 gap-4">
            <div>
              <label className="block text-sm font-medium text-slate-400 mb-1">
                Rok produkcji
              </label>
              <input
                type="number"
                required
                min="1900"
                max="2030"
                value={formData.productionYear}
                onChange={(e) =>
                  setFormData({ ...formData, productionYear: e.target.value })
                }
                className="w-full px-3 py-2 bg-slate-800 border border-slate-700 rounded-lg text-white focus:outline-none focus:border-amber-500/50"
              />
            </div>
            <div>
              <label className="block text-sm font-medium text-slate-400 mb-1">
                Nr rejestracyjny
              </label>
              <input
                type="text"
                required
                value={formData.registrationNumber}
                onChange={(e) =>
                  setFormData({
                    ...formData,
                    registrationNumber: e.target.value,
                  })
                }
                className="w-full px-3 py-2 bg-slate-800 border border-slate-700 rounded-lg text-white focus:outline-none focus:border-amber-500/50"
              />
            </div>
          </div>
          <div className="grid grid-cols-2 gap-4">
            <div>
              <label className="block text-sm font-medium text-slate-400 mb-1">
                Cena dzienna (PLN)
              </label>
              <input
                type="number"
                required
                min="1"
                step="0.01"
                value={formData.dailyPrice}
                onChange={(e) =>
                  setFormData({ ...formData, dailyPrice: e.target.value })
                }
                className="w-full px-3 py-2 bg-slate-800 border border-slate-700 rounded-lg text-white focus:outline-none focus:border-amber-500/50"
              />
            </div>
            <div>
              <label className="block text-sm font-medium text-slate-400 mb-1">
                Status
              </label>
              <select
                value={formData.status}
                onChange={(e) =>
                  setFormData({ ...formData, status: e.target.value })
                }
                className="w-full px-3 py-2 bg-slate-800 border border-slate-700 rounded-lg text-white focus:outline-none focus:border-amber-500/50"
              >
                <option value="AVAILABLE">Dostępny</option>
                <option value="RENTED">Wypożyczony</option>
                <option value="MAINTENANCE">Serwis</option>
              </select>
            </div>
          </div>
          <div>
            <label className="block text-sm font-medium text-slate-400 mb-1">
              Kategoria
            </label>
            <input
              type="text"
              value={formData.category}
              onChange={(e) =>
                setFormData({ ...formData, category: e.target.value })
              }
              placeholder="np. SUV, Sedan, Kombi..."
              className="w-full px-3 py-2 bg-slate-800 border border-slate-700 rounded-lg text-white placeholder-slate-600 focus:outline-none focus:border-amber-500/50"
            />
          </div>
          <div className="flex gap-3 pt-4">
            <button
              type="button"
              onClick={() => setModalOpen(false)}
              className="flex-1 px-4 py-2 bg-slate-800 hover:bg-slate-700 border border-slate-700 rounded-lg text-white transition-colors"
            >
              Anuluj
            </button>
            <button
              type="submit"
              className="flex-1 px-4 py-2 bg-amber-500 hover:bg-amber-400 text-black font-bold rounded-lg transition-colors"
            >
              {editingCar ? "Zapisz zmiany" : "Dodaj"}
            </button>
          </div>
        </form>
      </Modal>
    </div>
  );
};

// ============================================
// Customers Section
// ============================================
const CustomersSection = () => {
  const [customers, setCustomers] = useState([]);
  const [loading, setLoading] = useState(true);
  const [modalOpen, setModalOpen] = useState(false);
  const [editingCustomer, setEditingCustomer] = useState(null);
  const [searchTerm, setSearchTerm] = useState("");

  const [formData, setFormData] = useState({
    firstName: "",
    lastName: "",
    email: "",
    phone: "",
    licenseNumber: "",
  });

  useEffect(() => {
    loadCustomers();
  }, []);

  const loadCustomers = async () => {
    setLoading(true);
    try {
      const data = await api.getCustomers();
      setCustomers(Array.isArray(data) ? data : []);
    } catch (e) {
      console.error("Error loading customers:", e);
      setCustomers([]);
    }
    setLoading(false);
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    try {
      if (editingCustomer) {
        await api.updateCustomer(editingCustomer.id, formData);
      } else {
        await api.createCustomer(formData);
      }
      setModalOpen(false);
      setEditingCustomer(null);
      resetForm();
      loadCustomers();
    } catch (e) {
      console.error("Error saving customer:", e);
    }
  };

  const handleEdit = (customer) => {
    setEditingCustomer(customer);
    setFormData({
      firstName: customer.firstName,
      lastName: customer.lastName,
      email: customer.email,
      phone: customer.phone,
      licenseNumber: customer.licenseNumber,
    });
    setModalOpen(true);
  };

  const handleDelete = async (id) => {
    if (window.confirm("Czy na pewno chcesz usunąć tego klienta?")) {
      await api.deleteCustomer(id);
      loadCustomers();
    }
  };

  const resetForm = () => {
    setFormData({
      firstName: "",
      lastName: "",
      email: "",
      phone: "",
      licenseNumber: "",
    });
  };

  const filteredCustomers = customers.filter(
    (c) =>
      c.firstName?.toLowerCase().includes(searchTerm.toLowerCase()) ||
      c.lastName?.toLowerCase().includes(searchTerm.toLowerCase()) ||
      c.email?.toLowerCase().includes(searchTerm.toLowerCase())
  );

  return (
    <div className="space-y-6">
      <div className="flex flex-col sm:flex-row gap-4 justify-between items-start sm:items-center">
        <div className="relative flex-1 max-w-md">
          <Search className="absolute left-3 top-1/2 -translate-y-1/2 w-4 h-4 text-slate-500" />
          <input
            type="text"
            placeholder="Szukaj po imieniu, nazwisku lub email..."
            value={searchTerm}
            onChange={(e) => setSearchTerm(e.target.value)}
            className="w-full pl-10 pr-4 py-2 bg-slate-800/50 border border-slate-700 rounded-lg text-white placeholder-slate-500 focus:outline-none focus:border-amber-500/50 transition-colors"
          />
        </div>
        <div className="flex gap-2">
          <button
            onClick={loadCustomers}
            className="p-2 bg-slate-800 hover:bg-slate-700 border border-slate-700 rounded-lg transition-colors"
          >
            <RefreshCw className="w-5 h-5 text-slate-400" />
          </button>
          <button
            onClick={() => {
              resetForm();
              setEditingCustomer(null);
              setModalOpen(true);
            }}
            className="flex items-center gap-2 px-4 py-2 bg-amber-500 hover:bg-amber-400 text-black font-bold rounded-lg transition-colors"
          >
            <Plus className="w-5 h-5" />
            Dodaj klienta
          </button>
        </div>
      </div>

      {loading ? (
        <div className="text-center py-12 text-slate-400">Ładowanie...</div>
      ) : (
        <div className="grid gap-4 md:grid-cols-2 lg:grid-cols-3">
          {filteredCustomers.map((customer) => (
            <div
              key={customer.id}
              className="bg-slate-800/30 border border-slate-700 rounded-lg p-4 hover:border-slate-600 transition-colors"
            >
              <div className="flex justify-between items-start mb-3">
                <div>
                  <h3 className="font-semibold text-white">
                    {customer.firstName} {customer.lastName}
                  </h3>
                  <p className="text-sm text-slate-400">{customer.email}</p>
                </div>
                <div className="flex gap-1">
                  <button
                    onClick={() => handleEdit(customer)}
                    className="p-1.5 hover:bg-slate-700 rounded transition-colors"
                  >
                    <Edit2 className="w-4 h-4 text-slate-400" />
                  </button>
                  <button
                    onClick={() => handleDelete(customer.id)}
                    className="p-1.5 hover:bg-red-500/20 rounded transition-colors"
                  >
                    <Trash2 className="w-4 h-4 text-red-400" />
                  </button>
                </div>
              </div>
              <div className="space-y-1 text-sm">
                <div className="flex justify-between">
                  <span className="text-slate-500">Telefon:</span>
                  <span className="text-slate-300">{customer.phone}</span>
                </div>
                <div className="flex justify-between">
                  <span className="text-slate-500">Prawo jazdy:</span>
                  <code className="px-2 py-0.5 bg-slate-800 rounded text-amber-400 text-xs font-mono">
                    {customer.licenseNumber}
                  </code>
                </div>
              </div>
            </div>
          ))}
        </div>
      )}
      {!loading && filteredCustomers.length === 0 && (
        <div className="text-center py-12 text-slate-500">
          Brak klientów do wyświetlenia
        </div>
      )}

      <Modal
        isOpen={modalOpen}
        onClose={() => setModalOpen(false)}
        title={editingCustomer ? "Edytuj klienta" : "Dodaj klienta"}
      >
        <form onSubmit={handleSubmit} className="space-y-4">
          <div className="grid grid-cols-2 gap-4">
            <div>
              <label className="block text-sm font-medium text-slate-400 mb-1">
                Imię
              </label>
              <input
                type="text"
                required
                value={formData.firstName}
                onChange={(e) =>
                  setFormData({ ...formData, firstName: e.target.value })
                }
                className="w-full px-3 py-2 bg-slate-800 border border-slate-700 rounded-lg text-white focus:outline-none focus:border-amber-500/50"
              />
            </div>
            <div>
              <label className="block text-sm font-medium text-slate-400 mb-1">
                Nazwisko
              </label>
              <input
                type="text"
                required
                value={formData.lastName}
                onChange={(e) =>
                  setFormData({ ...formData, lastName: e.target.value })
                }
                className="w-full px-3 py-2 bg-slate-800 border border-slate-700 rounded-lg text-white focus:outline-none focus:border-amber-500/50"
              />
            </div>
          </div>
          <div>
            <label className="block text-sm font-medium text-slate-400 mb-1">
              Email
            </label>
            <input
              type="email"
              required
              value={formData.email}
              onChange={(e) =>
                setFormData({ ...formData, email: e.target.value })
              }
              className="w-full px-3 py-2 bg-slate-800 border border-slate-700 rounded-lg text-white focus:outline-none focus:border-amber-500/50"
            />
          </div>
          <div className="grid grid-cols-2 gap-4">
            <div>
              <label className="block text-sm font-medium text-slate-400 mb-1">
                Telefon
              </label>
              <input
                type="tel"
                required
                value={formData.phone}
                onChange={(e) =>
                  setFormData({ ...formData, phone: e.target.value })
                }
                className="w-full px-3 py-2 bg-slate-800 border border-slate-700 rounded-lg text-white focus:outline-none focus:border-amber-500/50"
              />
            </div>
            <div>
              <label className="block text-sm font-medium text-slate-400 mb-1">
                Nr prawa jazdy
              </label>
              <input
                type="text"
                required
                value={formData.licenseNumber}
                onChange={(e) =>
                  setFormData({ ...formData, licenseNumber: e.target.value })
                }
                className="w-full px-3 py-2 bg-slate-800 border border-slate-700 rounded-lg text-white focus:outline-none focus:border-amber-500/50"
              />
            </div>
          </div>
          <div className="flex gap-3 pt-4">
            <button
              type="button"
              onClick={() => setModalOpen(false)}
              className="flex-1 px-4 py-2 bg-slate-800 hover:bg-slate-700 border border-slate-700 rounded-lg text-white transition-colors"
            >
              Anuluj
            </button>
            <button
              type="submit"
              className="flex-1 px-4 py-2 bg-amber-500 hover:bg-amber-400 text-black font-bold rounded-lg transition-colors"
            >
              {editingCustomer ? "Zapisz zmiany" : "Dodaj"}
            </button>
          </div>
        </form>
      </Modal>
    </div>
  );
};

// ============================================
// Reservations Section
// ============================================
const ReservationsSection = () => {
  const [reservations, setReservations] = useState([]);
  const [customers, setCustomers] = useState([]);
  const [cars, setCars] = useState([]);
  const [loading, setLoading] = useState(true);
  const [modalOpen, setModalOpen] = useState(false);

  const [formData, setFormData] = useState({
    customerId: "",
    carId: "",
    startDate: "",
    endDate: "",
  });

  useEffect(() => {
    loadData();
  }, []);

  const loadData = async () => {
    setLoading(true);
    try {
      const [resData, custData, carsData] = await Promise.all([
        api.getReservations(),
        api.getCustomers(),
        api.getAvailableCars(),
      ]);
      setReservations(Array.isArray(resData) ? resData : []);
      setCustomers(Array.isArray(custData) ? custData : []);
      setCars(Array.isArray(carsData) ? carsData : []);
    } catch (e) {
      console.error("Error loading data:", e);
    }
    setLoading(false);
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    try {
      await api.createReservation(formData);
      setModalOpen(false);
      setFormData({ customerId: "", carId: "", startDate: "", endDate: "" });
      loadData();
    } catch (e) {
      console.error("Error creating reservation:", e);
    }
  };

  const handleStatusChange = async (id, newStatus) => {
    try {
      await api.updateReservationStatus(id, newStatus);
      loadData();
    } catch (e) {
      console.error("Error updating status:", e);
    }
  };

  const handleDelete = async (id) => {
    if (window.confirm("Czy na pewno chcesz anulować tę rezerwację?")) {
      await api.deleteReservation(id);
      loadData();
    }
  };

  return (
    <div className="space-y-6">
      <div className="flex justify-between items-center">
        <h2 className="text-lg font-semibold text-white">Lista rezerwacji</h2>
        <div className="flex gap-2">
          <button
            onClick={loadData}
            className="p-2 bg-slate-800 hover:bg-slate-700 border border-slate-700 rounded-lg transition-colors"
          >
            <RefreshCw className="w-5 h-5 text-slate-400" />
          </button>
          <button
            onClick={() => setModalOpen(true)}
            className="flex items-center gap-2 px-4 py-2 bg-amber-500 hover:bg-amber-400 text-black font-bold rounded-lg transition-colors"
          >
            <Plus className="w-5 h-5" />
            Nowa rezerwacja
          </button>
        </div>
      </div>

      {loading ? (
        <div className="text-center py-12 text-slate-400">Ładowanie...</div>
      ) : (
        <div className="space-y-3">
          {reservations.map((res) => (
            <div
              key={res.id}
              className="bg-slate-800/30 border border-slate-700 rounded-lg p-4 hover:border-slate-600 transition-colors"
            >
              <div className="flex flex-col md:flex-row md:items-center justify-between gap-4">
                <div className="flex-1">
                  <div className="flex items-center gap-3 mb-2">
                    <StatusBadge status={res.status} />
                    <span className="text-sm text-slate-500">#{res.id}</span>
                  </div>
                  <div className="grid grid-cols-2 md:grid-cols-4 gap-4 text-sm">
                    <div>
                      <span className="text-slate-500 block">Klient</span>
                      <span className="text-white">ID: {res.customerId}</span>
                    </div>
                    <div>
                      <span className="text-slate-500 block">Samochód</span>
                      <span className="text-white">ID: {res.carId}</span>
                    </div>
                    <div>
                      <span className="text-slate-500 block">Termin</span>
                      <span className="text-white">
                        {res.startDate} → {res.endDate}
                      </span>
                    </div>
                    <div>
                      <span className="text-slate-500 block">Koszt</span>
                      <span className="text-amber-400 font-bold">
                        {res.totalCost} PLN
                      </span>
                    </div>
                  </div>
                </div>
                <div className="flex gap-2">
                  {res.status === "PENDING" && (
                    <button
                      onClick={() => handleStatusChange(res.id, "CONFIRMED")}
                      className="px-3 py-1.5 bg-emerald-500/20 hover:bg-emerald-500/30 text-emerald-400 text-sm font-medium rounded transition-colors"
                    >
                      Potwierdź
                    </button>
                  )}
                  {res.status === "CONFIRMED" && (
                    <button
                      onClick={() => handleStatusChange(res.id, "ACTIVE")}
                      className="px-3 py-1.5 bg-blue-500/20 hover:bg-blue-500/30 text-blue-400 text-sm font-medium rounded transition-colors"
                    >
                      Aktywuj
                    </button>
                  )}
                  {res.status === "ACTIVE" && (
                    <button
                      onClick={() => handleStatusChange(res.id, "COMPLETED")}
                      className="px-3 py-1.5 bg-slate-500/20 hover:bg-slate-500/30 text-slate-400 text-sm font-medium rounded transition-colors"
                    >
                      Zakończ
                    </button>
                  )}
                  {(res.status === "PENDING" || res.status === "CONFIRMED") && (
                    <button
                      onClick={() => handleDelete(res.id)}
                      className="px-3 py-1.5 bg-red-500/20 hover:bg-red-500/30 text-red-400 text-sm font-medium rounded transition-colors"
                    >
                      Anuluj
                    </button>
                  )}
                </div>
              </div>
            </div>
          ))}
          {reservations.length === 0 && (
            <div className="text-center py-12 text-slate-500">
              Brak rezerwacji
            </div>
          )}
        </div>
      )}

      <Modal
        isOpen={modalOpen}
        onClose={() => setModalOpen(false)}
        title="Nowa rezerwacja"
      >
        <form onSubmit={handleSubmit} className="space-y-4">
          <div>
            <label className="block text-sm font-medium text-slate-400 mb-1">
              Klient
            </label>
            <select
              required
              value={formData.customerId}
              onChange={(e) =>
                setFormData({ ...formData, customerId: e.target.value })
              }
              className="w-full px-3 py-2 bg-slate-800 border border-slate-700 rounded-lg text-white focus:outline-none focus:border-amber-500/50"
            >
              <option value="">Wybierz klienta...</option>
              {customers.map((c) => (
                <option key={c.id} value={c.id}>
                  {c.firstName} {c.lastName} ({c.email})
                </option>
              ))}
            </select>
          </div>
          <div>
            <label className="block text-sm font-medium text-slate-400 mb-1">
              Samochód
            </label>
            <select
              required
              value={formData.carId}
              onChange={(e) =>
                setFormData({ ...formData, carId: e.target.value })
              }
              className="w-full px-3 py-2 bg-slate-800 border border-slate-700 rounded-lg text-white focus:outline-none focus:border-amber-500/50"
            >
              <option value="">Wybierz samochód...</option>
              {cars.map((c) => (
                <option key={c.id} value={c.id}>
                  {c.brand} {c.model} ({c.registrationNumber}) - {c.dailyPrice}{" "}
                  PLN/dzień
                </option>
              ))}
            </select>
          </div>
          <div className="grid grid-cols-2 gap-4">
            <div>
              <label className="block text-sm font-medium text-slate-400 mb-1">
                Data rozpoczęcia
              </label>
              <input
                type="date"
                required
                value={formData.startDate}
                onChange={(e) =>
                  setFormData({ ...formData, startDate: e.target.value })
                }
                className="w-full px-3 py-2 bg-slate-800 border border-slate-700 rounded-lg text-white focus:outline-none focus:border-amber-500/50"
              />
            </div>
            <div>
              <label className="block text-sm font-medium text-slate-400 mb-1">
                Data zakończenia
              </label>
              <input
                type="date"
                required
                value={formData.endDate}
                onChange={(e) =>
                  setFormData({ ...formData, endDate: e.target.value })
                }
                className="w-full px-3 py-2 bg-slate-800 border border-slate-700 rounded-lg text-white focus:outline-none focus:border-amber-500/50"
              />
            </div>
          </div>
          <div className="flex gap-3 pt-4">
            <button
              type="button"
              onClick={() => setModalOpen(false)}
              className="flex-1 px-4 py-2 bg-slate-800 hover:bg-slate-700 border border-slate-700 rounded-lg text-white transition-colors"
            >
              Anuluj
            </button>
            <button
              type="submit"
              className="flex-1 px-4 py-2 bg-amber-500 hover:bg-amber-400 text-black font-bold rounded-lg transition-colors"
            >
              Utwórz rezerwację
            </button>
          </div>
        </form>
      </Modal>
    </div>
  );
};

// ============================================
// Payments Section
// ============================================
const PaymentsSection = () => {
  const [payments, setPayments] = useState([]);
  const [reservations, setReservations] = useState([]);
  const [loading, setLoading] = useState(true);
  const [modalOpen, setModalOpen] = useState(false);

  const [formData, setFormData] = useState({
    reservationId: "",
    amount: "",
    paymentMethod: "CARD",
  });

  useEffect(() => {
    loadData();
  }, []);

  const loadData = async () => {
    setLoading(true);
    try {
      const [payData, resData] = await Promise.all([
        api.getPayments(),
        api.getReservations(),
      ]);
      setPayments(Array.isArray(payData) ? payData : []);
      setReservations(Array.isArray(resData) ? resData : []);
    } catch (e) {
      console.error("Error loading data:", e);
    }
    setLoading(false);
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    try {
      await api.createPayment(formData);
      setModalOpen(false);
      setFormData({ reservationId: "", amount: "", paymentMethod: "CARD" });
      loadData();
    } catch (e) {
      console.error("Error creating payment:", e);
    }
  };

  const handleProcess = async (id) => {
    try {
      await api.processPayment(id);
      loadData();
    } catch (e) {
      console.error("Error processing payment:", e);
    }
  };

  const methodLabels = {
    CARD: "Karta",
    CASH: "Gotówka",
    TRANSFER: "Przelew",
  };

  return (
    <div className="space-y-6">
      <div className="flex justify-between items-center">
        <h2 className="text-lg font-semibold text-white">Lista płatności</h2>
        <div className="flex gap-2">
          <button
            onClick={loadData}
            className="p-2 bg-slate-800 hover:bg-slate-700 border border-slate-700 rounded-lg transition-colors"
          >
            <RefreshCw className="w-5 h-5 text-slate-400" />
          </button>
          <button
            onClick={() => setModalOpen(true)}
            className="flex items-center gap-2 px-4 py-2 bg-amber-500 hover:bg-amber-400 text-black font-bold rounded-lg transition-colors"
          >
            <Plus className="w-5 h-5" />
            Nowa płatność
          </button>
        </div>
      </div>

      {loading ? (
        <div className="text-center py-12 text-slate-400">Ładowanie...</div>
      ) : (
        <div className="overflow-x-auto">
          <table className="w-full">
            <thead>
              <tr className="border-b border-slate-700">
                <th className="text-left py-3 px-4 text-xs font-bold uppercase tracking-wider text-slate-500">
                  ID
                </th>
                <th className="text-left py-3 px-4 text-xs font-bold uppercase tracking-wider text-slate-500">
                  Rezerwacja
                </th>
                <th className="text-left py-3 px-4 text-xs font-bold uppercase tracking-wider text-slate-500">
                  Kwota
                </th>
                <th className="text-left py-3 px-4 text-xs font-bold uppercase tracking-wider text-slate-500">
                  Metoda
                </th>
                <th className="text-left py-3 px-4 text-xs font-bold uppercase tracking-wider text-slate-500">
                  Status
                </th>
                <th className="text-left py-3 px-4 text-xs font-bold uppercase tracking-wider text-slate-500">
                  Data
                </th>
                <th className="text-right py-3 px-4 text-xs font-bold uppercase tracking-wider text-slate-500">
                  Akcje
                </th>
              </tr>
            </thead>
            <tbody>
              {payments.map((payment) => (
                <tr
                  key={payment.id}
                  className="border-b border-slate-800 hover:bg-slate-800/30 transition-colors"
                >
                  <td className="py-4 px-4 text-slate-400">#{payment.id}</td>
                  <td className="py-4 px-4 text-white">
                    Rez. #{payment.reservationId}
                  </td>
                  <td className="py-4 px-4 text-amber-400 font-bold">
                    {payment.amount} PLN
                  </td>
                  <td className="py-4 px-4 text-slate-300">
                    {methodLabels[payment.paymentMethod] ||
                      payment.paymentMethod}
                  </td>
                  <td className="py-4 px-4">
                    <StatusBadge status={payment.status} />
                  </td>
                  <td className="py-4 px-4 text-slate-400 text-sm">
                    {payment.paymentDate
                      ? new Date(payment.paymentDate).toLocaleString("pl-PL")
                      : "-"}
                  </td>
                  <td className="py-4 px-4">
                    <div className="flex justify-end">
                      {payment.status === "PENDING" && (
                        <button
                          onClick={() => handleProcess(payment.id)}
                          className="px-3 py-1.5 bg-emerald-500/20 hover:bg-emerald-500/30 text-emerald-400 text-sm font-medium rounded transition-colors"
                        >
                          Przetwórz
                        </button>
                      )}
                    </div>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
          {payments.length === 0 && (
            <div className="text-center py-12 text-slate-500">
              Brak płatności
            </div>
          )}
        </div>
      )}

      <Modal
        isOpen={modalOpen}
        onClose={() => setModalOpen(false)}
        title="Nowa płatność"
      >
        <form onSubmit={handleSubmit} className="space-y-4">
          <div>
            <label className="block text-sm font-medium text-slate-400 mb-1">
              Rezerwacja
            </label>
            <select
              required
              value={formData.reservationId}
              onChange={(e) => {
                const res = reservations.find((r) => r.id == e.target.value);
                setFormData({
                  ...formData,
                  reservationId: e.target.value,
                  amount: res ? res.totalCost : "",
                });
              }}
              className="w-full px-3 py-2 bg-slate-800 border border-slate-700 rounded-lg text-white focus:outline-none focus:border-amber-500/50"
            >
              <option value="">Wybierz rezerwację...</option>
              {reservations
                .filter((r) => r.status !== "CANCELLED")
                .map((r) => (
                  <option key={r.id} value={r.id}>
                    #{r.id} - {r.totalCost} PLN ({r.status})
                  </option>
                ))}
            </select>
          </div>
          <div className="grid grid-cols-2 gap-4">
            <div>
              <label className="block text-sm font-medium text-slate-400 mb-1">
                Kwota (PLN)
              </label>
              <input
                type="number"
                required
                min="0.01"
                step="0.01"
                value={formData.amount}
                onChange={(e) =>
                  setFormData({ ...formData, amount: e.target.value })
                }
                className="w-full px-3 py-2 bg-slate-800 border border-slate-700 rounded-lg text-white focus:outline-none focus:border-amber-500/50"
              />
            </div>
            <div>
              <label className="block text-sm font-medium text-slate-400 mb-1">
                Metoda płatności
              </label>
              <select
                value={formData.paymentMethod}
                onChange={(e) =>
                  setFormData({ ...formData, paymentMethod: e.target.value })
                }
                className="w-full px-3 py-2 bg-slate-800 border border-slate-700 rounded-lg text-white focus:outline-none focus:border-amber-500/50"
              >
                <option value="CARD">Karta</option>
                <option value="CASH">Gotówka</option>
                <option value="TRANSFER">Przelew</option>
              </select>
            </div>
          </div>
          <div className="flex gap-3 pt-4">
            <button
              type="button"
              onClick={() => setModalOpen(false)}
              className="flex-1 px-4 py-2 bg-slate-800 hover:bg-slate-700 border border-slate-700 rounded-lg text-white transition-colors"
            >
              Anuluj
            </button>
            <button
              type="submit"
              className="flex-1 px-4 py-2 bg-amber-500 hover:bg-amber-400 text-black font-bold rounded-lg transition-colors"
            >
              Zarejestruj płatność
            </button>
          </div>
        </form>
      </Modal>
    </div>
  );
};

// ============================================
// Main App Component
// ============================================
export default function CarRentalApp() {
  const [activeTab, setActiveTab] = useState("cars");

  const tabs = [
    { id: "cars", label: "Samochody", icon: Car },
    { id: "customers", label: "Klienci", icon: Users },
    { id: "reservations", label: "Rezerwacje", icon: Calendar },
    { id: "payments", label: "Płatności", icon: CreditCard },
  ];

  return (
    <div className="min-h-screen bg-slate-950 text-white">
      {/* Subtle grid pattern background */}
      <div className="fixed inset-0 bg-[linear-gradient(rgba(30,41,59,0.5)_1px,transparent_1px),linear-gradient(90deg,rgba(30,41,59,0.5)_1px,transparent_1px)] bg-[size:64px_64px] pointer-events-none" />

      <div className="relative">
        {/* Header */}
        <header className="border-b border-slate-800 bg-slate-950/80 backdrop-blur-sm sticky top-0 z-40">
          <div className="max-w-7xl mx-auto px-4 py-4">
            <div className="flex items-center gap-3">
              <div className="w-10 h-10 bg-amber-500 rounded-lg flex items-center justify-center">
                <Car className="w-6 h-6 text-black" />
              </div>
              <div>
                <h1 className="text-xl font-bold tracking-tight">Car Rental</h1>
                <p className="text-xs text-slate-500 uppercase tracking-widest">
                  System zarządzania
                </p>
              </div>
            </div>
          </div>
        </header>

        {/* Navigation */}
        <nav className="border-b border-slate-800 bg-slate-900/50 sticky top-[73px] z-30">
          <div className="max-w-7xl mx-auto px-4">
            <div className="flex gap-1 overflow-x-auto py-2">
              {tabs.map((tab) => {
                const Icon = tab.icon;
                return (
                  <button
                    key={tab.id}
                    onClick={() => setActiveTab(tab.id)}
                    className={`flex items-center gap-2 px-4 py-2 rounded-lg font-medium transition-all whitespace-nowrap ${
                      activeTab === tab.id
                        ? "bg-amber-500 text-black"
                        : "text-slate-400 hover:text-white hover:bg-slate-800"
                    }`}
                  >
                    <Icon className="w-4 h-4" />
                    {tab.label}
                  </button>
                );
              })}
            </div>
          </div>
        </nav>

        {/* Content */}
        <main className="max-w-7xl mx-auto px-4 py-8">
          {activeTab === "cars" && <CarsSection />}
          {activeTab === "customers" && <CustomersSection />}
          {activeTab === "reservations" && <ReservationsSection />}
          {activeTab === "payments" && <PaymentsSection />}
        </main>

        {/* Footer */}
        <footer className="border-t border-slate-800 py-6 mt-12">
          <div className="max-w-7xl mx-auto px-4 text-center text-sm text-slate-500">
            Car Rental Management System • API: {API_BASE}
          </div>
        </footer>
      </div>
    </div>
  );
}
