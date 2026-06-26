import { useState, useEffect } from 'react';
import { db } from './firebase';
import { 
  collection, 
  onSnapshot, 
  addDoc, 
  updateDoc, 
  deleteDoc, 
  doc 
} from 'firebase/firestore';

const predefinedCategories = ["Battery", "Inverter", "Li-ion Batteries", "Water Filters", "Solar"];

// SVG Icons
const SunIcon = () => (
  <svg width="22" height="22" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2.5" strokeLinecap="round" strokeLinejoin="round" style={{ color: '#f59e0b' }}><circle cx="12" cy="12" r="5"></circle><line x1="12" y1="1" x2="12" y2="3"></line><line x1="12" y1="21" x2="12" y2="23"></line><line x1="4.22" y1="4.22" x2="5.64" y2="5.64"></line><line x1="18.36" y1="18.36" x2="19.78" y2="19.78"></line><line x1="1" y1="12" x2="3" y2="12"></line><line x1="21" y1="12" x2="23" y2="12"></line><line x1="4.22" y1="19.78" x2="5.64" y2="18.36"></line><line x1="18.36" y1="5.64" x2="19.78" y2="4.22"></line></svg>
);

const DashboardIcon = () => (
  <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round"><rect x="3" y="3" width="7" height="9"></rect><rect x="14" y="3" width="7" height="5"></rect><rect x="14" y="12" width="7" height="9"></rect><rect x="3" y="16" width="7" height="5"></rect></svg>
);

const ProductsIcon = () => (
  <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round"><path d="M21 16V8a2 2 0 0 0-1-1.73l-7-4a2 2 0 0 0-2 0l-7 4A2 2 0 0 0 3 8v8a2 2 0 0 0 1 1.73l7 4a2 2 0 0 0 2 0l7-4A2 2 0 0 0 21 16z"></path><polyline points="3.27 6.96 12 12.01 20.73 6.96"></polyline><line x1="12" y1="22.08" x2="12" y2="12"></line></svg>
);

const UsersIcon = () => (
  <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round"><path d="M17 21v-2a4 4 0 0 0-4-4H5a4 4 0 0 0-4 4v2"></path><circle cx="9" cy="7" r="4"></circle><path d="M23 21v-2a4 4 0 0 0-3-3.87"></path><path d="M16 3.13a4 4 0 0 1 0 7.75"></path></svg>
);

const PromoIcon = () => (
  <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round"><path d="M4 15s1-1 4-1 5 2 8 2 4-1 4-1V3s-1 1-4 1-5-2-8-2-4 1-4 1z"></path><line x1="4" y1="22" x2="4" y2="15"></line></svg>
);

const SupportIcon = () => (
  <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round"><path d="M4 4h16c1.1 0 2 .9 2 2v12c0 1.1-.9 2-2 2H4c-1.1 0-2-.9-2-2V6c0-1.1.9-2 2-2z"></path><polyline points="22,6 12,13 2,6"></polyline></svg>
);

const AlertIcon = () => (
  <svg width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round"><path d="M10.29 3.86L1.82 18a2 2 0 0 0 1.71 3h16.94a2 2 0 0 0 1.71-3L13.71 3.86a2 2 0 0 0-3.42 0z"></path><line x1="12" y1="9" x2="12" y2="13"></line><line x1="12" y1="17" x2="12.01" y2="17"></line></svg>
);

const CameraIcon = () => (
  <svg width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round" style={{ opacity: 0.5 }}><path d="M23 19a2 2 0 0 1-2 2H3a2 2 0 0 1-2-2V8a2 2 0 0 1 2-2h4l2-3h6l2 3h4a2 2 0 0 1 2 2z"></path><circle cx="12" cy="13" r="4"></circle></svg>
);

const EditIcon = () => (
  <svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round"><path d="M12 20h9"></path><path d="M16.5 3.5a2.121 2.121 0 0 1 3 3L7 19l-4 1 1-4L16.5 3.5z"></path></svg>
);

const TrashIcon = () => (
  <svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2.5" strokeLinecap="round" strokeLinejoin="round"><polyline points="3 6 5 6 21 6"></polyline><path d="M19 6v14a2 2 0 0 1-2 2H7a2 2 0 0 1-2-2V6m3 0V4a2 2 0 0 1 2-2h4a2 2 0 0 1 2 2v2"></path><line x1="10" y1="11" x2="10" y2="17"></line><line x1="14" y1="11" x2="14" y2="17"></line></svg>
);

const PlusIcon = () => (
  <svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2.5" strokeLinecap="round" strokeLinejoin="round"><line x1="12" y1="5" x2="12" y2="19"></line><line x1="5" y1="12" x2="19" y2="12"></line></svg>
);

const MessageIcon = () => (
  <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round"><path d="M21 15a2 2 0 0 1-2 2H7l-4 4V5a2 2 0 0 1 2-2h14a2 2 0 0 1 2 2z"></path></svg>
);

const LoginMonitorIcon = () => (
  <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round"><path d="M15 3h4a2 2 0 0 1 2 2v14a2 2 0 0 1-2 2h-4"></path><polyline points="10 17 15 12 10 7"></polyline><line x1="15" y1="12" x2="3" y2="12"></line></svg>
);
function App() {
  const [activeTab, setActiveTab] = useState('dashboard');
  const [users, setUsers] = useState([]);
  const [systemLogs, setSystemLogs] = useState([]);
  const [loginActivity, setLoginActivity] = useState([]);
  const [loginMonitorSubTab, setLoginMonitorSubTab] = useState('feed');
  const [products, setProducts] = useState([]);
  const [offers, setOffers] = useState([]);
  const [enquiries, setEnquiries] = useState([]);
  const [filterCategory, setFilterCategory] = useState('All');
  
  // Product Form/Modal states
  const [showModal, setShowModal] = useState(false);
  const [editingProduct, setEditingProduct] = useState(null);
  const [formName, setFormName] = useState('');
  const [formDesc, setFormDesc] = useState('');
  const [formPrice, setFormPrice] = useState('');
  const [formProps, setFormProps] = useState('');
  const [formStock, setFormStock] = useState('10');
  const [formCategory, setFormCategory] = useState('Battery');
  const [customCategory, setCustomCategory] = useState('');
  const [formImages, setFormImages] = useState([]);

  // Promo Offer Form/Modal states
  const [showOfferModal, setShowOfferModal] = useState(false);
  const [offerTitle, setOfferTitle] = useState('');
  const [offerImage, setOfferImage] = useState('');

  // Support Inbox states
  const [selectedEnquiry, setSelectedEnquiry] = useState(null);
  const [supportFilter, setSupportFilter] = useState('All');

  // Fetch users in real time
  useEffect(() => {
    const unsub = onSnapshot(collection(db, 'users'), (snapshot) => {
      const usersData = snapshot.docs.map(doc => ({
        id: doc.id,
        ...doc.data()
      }));
      setUsers(usersData);
    }, (error) => {
      console.error("Firestore users listener error: ", error);
    });
    return () => unsub();
  }, []);

  // Fetch products in real time
  useEffect(() => {
    const unsub = onSnapshot(collection(db, 'products'), (snapshot) => {
      const productsData = snapshot.docs.map(doc => ({
        id: doc.id,
        ...doc.data()
      }));
      setProducts(productsData);
    }, (error) => {
      console.error("Firestore products listener error: ", error);
    });
    return () => unsub();
  }, []);

  // Fetch offers in real time
  useEffect(() => {
    const unsub = onSnapshot(collection(db, 'offers'), (snapshot) => {
      const offersData = snapshot.docs.map(doc => ({
        id: doc.id,
        ...doc.data()
      }));
      setOffers(offersData);
    }, (error) => {
      console.error("Firestore offers listener error: ", error);
    });
    return () => unsub();
  }, []);

  // Fetch enquiries in real time
  useEffect(() => {
    const unsub = onSnapshot(collection(db, 'enquiries'), (snapshot) => {
      const enquiriesData = snapshot.docs.map(doc => ({
        id: doc.id,
        ...doc.data()
      }));
      enquiriesData.sort((a, b) => (b.timestamp || 0) - (a.timestamp || 0));
      setEnquiries(enquiriesData);
    }, (error) => {
      console.error("Firestore enquiries listener error: ", error);
    });
    return () => unsub();
  }, []);

  // Fetch system logs in real time
  useEffect(() => {
    const unsub = onSnapshot(collection(db, 'system_logs'), (snapshot) => {
      const logsData = snapshot.docs.map(doc => ({
        id: doc.id,
        ...doc.data()
      }));
      logsData.sort((a, b) => (b.timestamp || 0) - (a.timestamp || 0));
      setSystemLogs(logsData);
    }, (error) => {
      console.error("Firestore system_logs listener error: ", error);
    });
    return () => unsub();
  }, []);

  // Fetch login activity in real time
  useEffect(() => {
    const unsub = onSnapshot(collection(db, 'login_activity'), (snapshot) => {
      const activityData = snapshot.docs.map(doc => ({
        id: doc.id,
        ...doc.data()
      }));
      activityData.sort((a, b) => (b.timestamp || 0) - (a.timestamp || 0));
      setLoginActivity(activityData);
    }, (error) => {
      console.error("Firestore login_activity listener error: ", error);
    });
    return () => unsub();
  }, []);

  // Convert uploaded image file to Base64 string (Products)
  const handleImageUpload = (e) => {
    const files = Array.from(e.target.files);
    files.forEach(file => {
      const reader = new FileReader();
      reader.onloadend = () => {
        setFormImages(prev => [...prev, reader.result]);
      };
      reader.readAsDataURL(file);
    });
  };

  // Convert uploaded image file to Base64 string (Offers)
  const handleOfferImageUpload = (e) => {
    const file = e.target.files[0];
    if (file) {
      const reader = new FileReader();
      reader.onloadend = () => {
        setOfferImage(reader.result);
      };
      reader.readAsDataURL(file);
    }
  };

  // Open modal for Adding a new product
  const openAddModal = () => {
    setEditingProduct(null);
    setFormName('');
    setFormDesc('');
    setFormPrice('');
    setFormProps('');
    setFormStock('10');
    setFormCategory('Battery');
    setCustomCategory('');
    setFormImages([]);
    setShowModal(true);
  };

  // Open modal for Editing an existing product
  const openEditModal = (product) => {
    setEditingProduct(product);
    setFormName(product.name || '');
    setFormDesc(product.description || '');
    setFormPrice(product.price || '');
    setFormProps(product.properties || '');
    setFormStock(product.stock !== undefined ? String(product.stock) : '10');
    setFormImages(product.images || (product.image ? [product.image] : []));

    const cat = product.category || '';
    if (predefinedCategories.includes(cat)) {
      setFormCategory(cat);
      setCustomCategory('');
    } else if (cat) {
      setFormCategory('Other');
      setCustomCategory(cat);
    } else {
      setFormCategory('Battery');
      setCustomCategory('');
    }

    setShowModal(true);
  };

  // Submit Product Form (Create or Update)
  const handleSubmitProduct = async (e) => {
    e.preventDefault();
    if (!formName.trim() || !formPrice.trim() || !formStock.trim()) {
      alert("Please fill in Name, Price, and Stock quantity.");
      return;
    }

    const finalCategory = formCategory === 'Other' ? customCategory.trim() : formCategory;
    if (!finalCategory) {
      alert("Please specify a product category.");
      return;
    }

    const parsedPrice = parseFloat(formPrice) || 0;
    const parsedStock = parseInt(formStock, 10) || 0;

    const productPayload = {
      name: formName.trim(),
      description: formDesc.trim(),
      price: parsedPrice,
      properties: formProps.trim(),
      stock: parsedStock,
      category: finalCategory,
      image: formImages[0] || '',
      images: formImages
    };

    try {
      if (editingProduct) {
        const productRef = doc(db, 'products', editingProduct.id);
        await updateDoc(productRef, productPayload);
        await logActivity("Product Updated", `Updated: ${formName.trim()}`, "product_update");
        alert(`Product "${formName.trim()}" updated successfully!`);
      } else {
        await addDoc(collection(db, 'products'), productPayload);
        await logActivity("Product Added", `Added: ${formName.trim()}`, "product_add");
        alert(`Product "${formName.trim()}" added successfully!`);
      }
      setShowModal(false);
    } catch (err) {
      console.error("Error saving product: ", err);
      alert("Failed to save product details. Please try again.");
    }
  };

  // Delete product
  const handleDeleteProduct = async (id, productName) => {
    if (window.confirm(`Are you sure you want to delete "${productName}"?`)) {
      try {
        await deleteDoc(doc(db, 'products', id));
        await logActivity("Product Deleted", `Deleted: ${productName}`, "product_delete");
      } catch (err) {
        console.error("Error deleting product: ", err);
      }
    }
  };

  // Adjust stock quantity quickly using +/- buttons
  const adjustStock = async (id, currentStock, amount) => {
    const newStock = Math.max(0, (parseInt(currentStock, 10) || 0) + amount);
    try {
      const productRef = doc(db, 'products', id);
      await updateDoc(productRef, { stock: newStock });
    } catch (err) {
      console.error("Error updating stock quantity: ", err);
    }
  };

  // Helper to log server-side actions to system_logs collection
  const logActivity = async (title, details, type) => {
    try {
      await addDoc(collection(db, 'system_logs'), {
        title,
        details,
        type,
        timestamp: Date.now()
      });
    } catch (err) {
      console.error("Failed to log activity: ", err);
    }
  };

  // Delete user from directory
  const handleDeleteUser = async (userId, userName, userEmail) => {
    if (window.confirm(`Are you sure you want to delete user "${userName}" (${userEmail})? This action cannot be undone.`)) {
      try {
        await deleteDoc(doc(db, 'users', userId));
        await logActivity("User Account Deleted by Admin", `Deleted: ${userName} (${userEmail})`, "user_delete");
      } catch (err) {
        console.error("Error deleting user: ", err);
        alert("Failed to delete user account.");
      }
    }
  };

  // Submit Promo Offer
  const handleSubmitOffer = async (e) => {
    e.preventDefault();
    if (!offerImage) {
      alert("Please upload a promo image banner.");
      return;
    }
    try {
      const titleText = offerTitle.trim() || 'Promo Banner';
      await addDoc(collection(db, 'offers'), {
        title: titleText,
        image: offerImage
      });
      await logActivity("Promo Banner Added", `Added banner: ${titleText}`, "offer_add");
      setShowOfferModal(false);
      setOfferTitle('');
      setOfferImage('');
    } catch (err) {
      console.error("Error saving offer: ", err);
      alert("Failed to save promo offer.");
    }
  };

  // Delete promo offer
  const handleDeleteOffer = async (id, title) => {
    if (window.confirm(`Are you sure you want to delete promo banner "${title}"?`)) {
      try {
        await deleteDoc(doc(db, 'offers', id));
        await logActivity("Promo Banner Deleted", `Deleted banner: ${title}`, "offer_delete");
      } catch (err) {
        console.error("Error deleting offer: ", err);
      }
    }
  };

  // Update Enquiry Status
  const handleUpdateEnquiryStatus = async (id, newStatus) => {
    try {
      const enquiryRef = doc(db, 'enquiries', id);
      await updateDoc(enquiryRef, { status: newStatus });
      if (selectedEnquiry && selectedEnquiry.id === id) {
        setSelectedEnquiry(prev => ({ ...prev, status: newStatus }));
      }
      await logActivity("Support Ticket Updated", `Ticket "${selectedEnquiry?.subject || id}" status changed to ${newStatus}`, "support_update");
    } catch (err) {
      console.error("Error updating enquiry status: ", err);
      alert("Failed to update ticket status.");
    }
  };

  // Seed Demo Data
  const seedDemoData = async () => {
    if (products.length > 0 || offers.length > 0 || enquiries.length > 0) {
      if (!window.confirm("Seeding will add sample products, offers, and support tickets to your database. Do you want to continue?")) {
        return;
      }
    }

    const createPlaceholderImage = (color1, color2, label) => {
      const canvas = document.createElement('canvas');
      canvas.width = 400;
      canvas.height = 250;
      const ctx = canvas.getContext('2d');
      
      const grad = ctx.createLinearGradient(0, 0, 400, 250);
      grad.addColorStop(0, color1);
      grad.addColorStop(1, color2);
      ctx.fillStyle = grad;
      ctx.fillRect(0, 0, 400, 250);
      
      ctx.strokeStyle = 'rgba(255, 255, 255, 0.08)';
      ctx.lineWidth = 1.5;
      for (let i = 0; i < 400; i += 40) {
        ctx.beginPath();
        ctx.moveTo(i, 0);
        ctx.lineTo(i, 250);
        ctx.stroke();
      }
      
      ctx.fillStyle = 'rgba(255, 255, 255, 0.12)';
      ctx.beginPath();
      ctx.arc(200, 110, 45, 0, Math.PI * 2);
      ctx.fill();
      
      ctx.fillStyle = '#ffffff';
      ctx.font = 'bold 22px system-ui, sans-serif';
      ctx.textAlign = 'center';
      ctx.fillText(label, 200, 190);
      
      ctx.fillStyle = 'rgba(255, 255, 255, 0.8)';
      ctx.font = 'bold 11px system-ui, sans-serif';
      ctx.fillText("⚡ SUNBATTERIES ENERGY", 200, 115);
      
      return canvas.toDataURL('image/png');
    };

    try {
      const sampleProducts = [
        {
          name: "SunMax 150Ah Solar Tubular Battery",
          description: "Heavy-duty deep cycle tubular battery designed for long-lasting solar backup systems. Built to survive frequent outages.",
          price: 15499,
          properties: "12V, 150Ah, C10 Rated, Warranty: 60 Months, Weight: 52kg",
          stock: 15,
          category: "Battery",
          image: createPlaceholderImage("#f59e0b", "#d97706", "SunMax Tubular Battery")
        },
        {
          name: "VoltSync 1100VA Pure Sine Wave Inverter",
          description: "Smart home UPS with intelligent charging algorithm and pure sine wave output. Safe for sensitive electronics.",
          price: 8299,
          properties: "1100VA, 12V DC Input, 220V AC Output, Efficiency: >85%",
          stock: 12,
          category: "Inverter",
          image: createPlaceholderImage("#3b82f6", "#1d4ed8", "VoltSync Inverter")
        },
        {
          name: "LithiumCell 24V 100Ah Storage Wall",
          description: "Next-gen Lithium Iron Phosphate (LiFePO4) solar storage pack. 10x longer cycle life than lead-acid.",
          price: 68000,
          properties: "25.6V, 100Ah, 2.5kWh Capacity, 4000+ Cycles, Weight: 28kg",
          stock: 4,
          category: "Li-ion Batteries",
          image: createPlaceholderImage("#10b981", "#047857", "Lithium Storage Wall")
        },
        {
          name: "AquaPure Ro+UV+UF Copper Purifier",
          description: "Advanced 7-stage water purifier with mineral enrichment and active copper technology for pure, healthy water.",
          price: 12499,
          properties: "8 Litre Storage, RO Membrane: 75 GPD, UV LED Lamp, TDS controller",
          stock: 8,
          category: "Water Filters",
          image: createPlaceholderImage("#06b6d4", "#0891b2", "AquaPure RO System")
        },
        {
          name: "SolarGrid 400W Monocrystalline Panel",
          description: "High efficiency monocrystalline PERC solar panels. Anti-reflective glass and rugged anodized aluminum frame.",
          price: 16500,
          properties: "400W Peak, Open Circuit Voltage: 48.9V, Efficiency: 20.4%, 25-Year Warranty",
          stock: 20,
          category: "Solar",
          image: createPlaceholderImage("#6366f1", "#4f46e5", "400W Solar Panel")
        }
      ];

      for (const prod of sampleProducts) {
        await addDoc(collection(db, 'products'), prod);
      }

      const sampleOffers = [
        {
          title: "Mega Monsoon Sale: 20% Off Batteries!",
          image: createPlaceholderImage("#ef4444", "#b91c1c", "MONSOON SUPER OFFER ⛈️")
        },
        {
          title: "Go Solar Today: Free Installation on Li-ion Wall!",
          image: createPlaceholderImage("#f59e0b", "#10b981", "FREE SOLAR SETUP ☀️")
        }
      ];

      for (const offer of sampleOffers) {
        await addDoc(collection(db, 'offers'), offer);
      }

      const sampleEnquiries = [
        {
          uid: "preview_uid",
          userName: "John Doe",
          userEmail: "john.doe@example.com",
          type: "Complaint",
          subject: "Inverter making buzzing noise",
          message: "I purchased the VoltSync 1100VA inverter yesterday. When it switches to battery mode, it makes a loud high-pitched buzzing noise. Please advise.",
          status: "Pending",
          timestamp: Date.now() - 3600000 * 2
        },
        {
          uid: "preview_uid",
          userName: "John Doe",
          userEmail: "john.doe@example.com",
          type: "Enquiry",
          subject: "Quotation for 3kW Solar Panel Grid",
          message: "I want to install a full solar grid on my rooftop. Please send me a quote for the 400W Monocrystalline panels along with installation charges.",
          status: "In Progress",
          timestamp: Date.now() - 3600000 * 5
        }
      ];

      for (const enq of sampleEnquiries) {
        await addDoc(collection(db, 'enquiries'), enq);
      }

      alert("Demo data seeded successfully! All products, promo offers, and complaints have been added to Firestore.");
    } catch (err) {
      console.error("Error seeding database: ", err);
      alert("Failed to seed demo data: " + err.message);
    }
  };

  // Stats calculation
  const lowStockThreshold = 5;
  const lowStockCount = products.filter(p => (p.stock !== undefined ? p.stock : 0) <= lowStockThreshold).length;

  // Dynamically aggregate all available categories (predefined + custom from database)
  const allCategoriesList = ['All', ...predefinedCategories, ...products.reduce((acc, p) => {
    if (p.category && !predefinedCategories.includes(p.category) && !acc.includes(p.category)) {
      acc.push(p.category);
    }
    return acc;
  }, [])];

  const filteredProducts = filterCategory === 'All'
    ? products
    : products.filter(p => p.category === filterCategory);

  return (
    <div className="admin-container">
      {/* Sidebar Navigation */}
      <aside className="sidebar">
        <div className="sidebar-title">
          <SunIcon /> SUNBATTERIES
        </div>
        <button 
          onClick={openAddModal}
          style={{
            margin: '0 16px 20px 16px',
            background: 'linear-gradient(90deg, #f59e0b 0%, #ea580c 100%)',
            color: '#0c0a09',
            border: 'none',
            borderRadius: '24px',
            padding: '12px 18px',
            fontSize: '14px',
            fontWeight: '800',
            cursor: 'pointer',
            display: 'flex',
            alignItems: 'center',
            justifyContent: 'center',
            gap: '8px',
            boxShadow: '0 4px 12px rgba(245, 158, 11, 0.25)',
            transition: 'transform 0.2s, box-shadow 0.2s'
          }}
          className="popped-add-btn"
        >
          <PlusIcon /> Add Product
        </button>
        <ul className="nav-list">
          <li 
            className={`nav-item ${activeTab === 'dashboard' ? 'active' : ''}`}
            onClick={() => setActiveTab('dashboard')}
          >
            <DashboardIcon /> Dashboard
          </li>
          <li 
            className={`nav-item ${activeTab === 'products' ? 'active' : ''}`}
            onClick={() => setActiveTab('products')}
          >
            <ProductsIcon /> Products Catalog
          </li>
          <li 
            className={`nav-item ${activeTab === 'users' ? 'active' : ''}`}
            onClick={() => setActiveTab('users')}
          >
            <UsersIcon /> User Directory
          </li>
          <li 
            className={`nav-item ${activeTab === 'offers' ? 'active' : ''}`}
            onClick={() => setActiveTab('offers')}
          >
            <PromoIcon /> Promo Offers
          </li>
          <li 
            className={`nav-item ${activeTab === 'support' ? 'active' : ''}`}
            onClick={() => setActiveTab('support')}
          >
            <SupportIcon /> Support Inbox
          </li>
          <li 
            className={`nav-item ${activeTab === 'logs' ? 'active' : ''}`}
            onClick={() => setActiveTab('logs')}
          >
            <MessageIcon /> System Logs
          </li>
          <li 
            className={`nav-item ${activeTab === 'login_monitor' ? 'active' : ''}`}
            onClick={() => setActiveTab('login_monitor')}
            style={{ position: 'relative' }}
          >
            <LoginMonitorIcon /> Login Monitor
            {loginActivity.filter(e => {
              const fiveMinAgo = Date.now() - 5 * 60 * 1000;
              return e.timestamp > fiveMinAgo && e.event === 'login';
            }).length > 0 && (
              <span style={{
                position: 'absolute', right: '12px', top: '50%', transform: 'translateY(-50%)',
                background: '#22c55e', borderRadius: '50%', width: '8px', height: '8px',
                display: 'inline-block', boxShadow: '0 0 6px #22c55e'
              }} />
            )}
          </li>
        </ul>
      </aside>

      {/* Main Content Area */}
      <main className="main-content">
        
        {/* Dashboard Tab */}
        {activeTab === 'dashboard' && (
          <div className="animated-fade-in">
            <header className="header">
              <div className="header-title">
                <h1>Overview Dashboard</h1>
                <p>Real-time analytics and inventory status</p>
              </div>
            </header>

            {/* Stats Cards */}
            <div className="stats-grid">
              <div className="card stat-card">
                <div className="stat-icon"><UsersIcon /></div>
                <div className="stat-info">
                  <h3>Total Registered Users</h3>
                  <p>{users.length}</p>
                </div>
              </div>
              <div className="card stat-card">
                <div className="stat-icon"><ProductsIcon /></div>
                <div className="stat-info">
                  <h3>Total Products Cataloged</h3>
                  <p>{products.length}</p>
                </div>
              </div>
              <div className="card stat-card">
                <div className="stat-icon"><AlertIcon /></div>
                <div className="stat-info">
                  <h3>Low Stock Alerts</h3>
                  <p style={{ color: lowStockCount > 0 ? '#ef4444' : '#ffffff' }}>{lowStockCount}</p>
                </div>
              </div>
            </div>

            {/* Quick Actions / Recent Activity */}
            <div className="card" style={{ marginBottom: '32px' }}>
              <h2 style={{ margin: '0 0 16px 0', fontSize: '18px', fontWeight: '700' }}>Quick Inventory Check</h2>
              <div className="table-wrapper">
                <table>
                  <thead>
                    <tr>
                      <th>Product Name</th>
                      <th>Category</th>
                      <th>Price</th>
                      <th>Quantity Left</th>
                      <th>Status Badge</th>
                      <th>Stock Quick Actions</th>
                    </tr>
                  </thead>
                  <tbody>
                    {products.length === 0 ? (
                      <tr>
                        <td colSpan="6" style={{ textAlign: 'center', color: '#78716c', padding: '24px' }}>
                          No products found. Go to the Products Catalog to add one.
                        </td>
                      </tr>
                    ) : (
                      products.slice(0, 5).map(product => {
                        const stockVal = product.stock !== undefined ? product.stock : 0;
                        let badgeClass = "badge-success";
                        let badgeLabel = "In Stock";
                        if (stockVal === 0) {
                          badgeClass = "badge-danger";
                          badgeLabel = "Out of Stock";
                        } else if (stockVal <= lowStockThreshold) {
                          badgeClass = "badge-warning";
                          badgeLabel = "Low Stock";
                        }

                        return (
                          <tr key={product.id}>
                            <td style={{ fontWeight: '600' }}>{product.name}</td>
                            <td>
                              <span className="badge badge-secondary" style={{ textTransform: 'none' }}>
                                {product.category || 'General'}
                              </span>
                            </td>
                            <td>₹{parseFloat(product.price || 0).toFixed(2)}</td>
                            <td style={{ fontWeight: '700' }}>{stockVal} items</td>
                            <td>
                              <span className={`badge ${badgeClass}`}>{badgeLabel}</span>
                            </td>
                            <td>
                              <div className="stock-control" style={{ display: 'inline-flex' }}>
                                <button className="stock-btn" onClick={() => adjustStock(product.id, stockVal, -1)}>-</button>
                                <span className="stock-val">{stockVal}</span>
                                <button className="stock-btn" onClick={() => adjustStock(product.id, stockVal, 1)}>+</button>
                              </div>
                            </td>
                          </tr>
                        );
                      })
                    )}
                  </tbody>
                </table>
              </div>
            </div>
          </div>
        )}

        {/* Products Tab */}
        {activeTab === 'products' && (
          <div className="animated-fade-in">
            <header className="header">
              <div className="header-title">
                <h1>Products Catalog</h1>
                <p>Manage product info, descriptions, pricing, and stock levels</p>
              </div>
              <button className="btn" onClick={openAddModal}>
                <PlusIcon /> Add New Product
              </button>
            </header>

            {/* Category Filter Bar */}
            <div style={{ display: 'flex', gap: '8px', marginBottom: '24px', flexWrap: 'wrap', alignItems: 'center' }}>
              <span style={{ fontSize: '13px', fontWeight: '600', color: '#78716c', marginRight: '8px' }}>Filter:</span>
              {allCategoriesList.map(cat => (
                <button 
                  key={cat} 
                  className={`btn btn-secondary ${filterCategory === cat ? 'active' : ''}`}
                  style={{ padding: '6px 14px', borderRadius: '20px', fontSize: '12px' }}
                  onClick={() => setFilterCategory(cat)}
                >
                  {cat}
                </button>
              ))}
            </div>

            {/* Products Grid */}
            <div className="products-grid">
              {filteredProducts.length === 0 ? (
                <div className="card" style={{ gridColumn: '1 / -1', textAlign: 'center', padding: '48px', color: '#78716c' }}>
                  <p style={{ fontSize: '18px', margin: '0 0 16px 0' }}>No products found in this category.</p>
                  <button className="btn" onClick={openAddModal}>Add Product</button>
                </div>
              ) : (
                filteredProducts.map(product => {
                  const stockVal = product.stock !== undefined ? product.stock : 0;
                  let badgeClass = "badge-success";
                  let badgeLabel = "In Stock";
                  if (stockVal === 0) {
                    badgeClass = "badge-danger";
                    badgeLabel = "Out of Stock";
                  } else if (stockVal <= lowStockThreshold) {
                    badgeClass = "badge-warning";
                    badgeLabel = "Low Stock";
                  }

                  return (
                    <div key={product.id} className="card product-card">
                      {product.image ? (
                        <img src={product.image} className="product-img" alt={product.name} />
                      ) : (
                        <div className="product-no-img"><CameraIcon /></div>
                      )}
                      
                      <div className="product-info">
                        <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'flex-start', marginBottom: '4px' }}>
                          <span className="badge badge-secondary" style={{ fontSize: '10px', textTransform: 'none', background: 'rgba(245, 158, 11, 0.08)', color: '#f59e0b', borderColor: 'rgba(245, 158, 11, 0.15)' }}>
                            {product.category || 'General'}
                          </span>
                          <span className={`badge ${badgeClass}`} style={{ fontSize: '9px' }}>{badgeLabel}</span>
                        </div>
                        <h3>{product.name}</h3>
                        <p className="product-desc">{product.description || 'No description provided.'}</p>
                        
                        {product.properties && (
                          <div style={{ fontSize: '11px', color: '#a8a29e', background: 'rgba(255,255,255,0.03)', padding: '6px 10px', borderRadius: '6px', marginBottom: '12px' }}>
                            <strong>Specs:</strong> {product.properties}
                          </div>
                        )}
                        
                        <div className="product-meta">
                          <span className="product-price">₹{parseFloat(product.price || 0).toFixed(2)}</span>
                          
                          {/* Stock Quick Increment/Decrement */}
                          <div className="stock-control">
                            <button className="stock-btn" onClick={() => adjustStock(product.id, stockVal, -1)}>-</button>
                            <span className="stock-val">{stockVal}</span>
                            <button className="stock-btn" onClick={() => adjustStock(product.id, stockVal, 1)}>+</button>
                          </div>
                        </div>

                        <div style={{ display: 'flex', gap: '8px', marginTop: '16px' }}>
                          <button className="btn btn-secondary" style={{ flex: 1, padding: '8px 12px', fontSize: '12px' }} onClick={() => openEditModal(product)}>
                            <EditIcon /> Edit
                          </button>
                          <button className="btn btn-danger" style={{ padding: '8px 12px', fontSize: '12px' }} onClick={() => handleDeleteProduct(product.id, product.name)}>
                            <TrashIcon />
                          </button>
                        </div>
                      </div>
                    </div>
                  );
                })
              )}
            </div>
          </div>
        )}

        {/* Users Tab */}
        {activeTab === 'users' && (
          <div className="animated-fade-in">
            <header className="header">
              <div className="header-title">
                <h1>User Directory</h1>
                <p>Registered customers and delivery information synced from Mobile app</p>
              </div>
              <div style={{ display: 'flex', gap: '16px', alignItems: 'center' }}>
                <span style={{ fontSize: '13px', color: '#78716c' }}>
                  <span style={{ fontWeight: '700', color: '#22c55e' }}>{users.filter(u => u.isOnline).length}</span> online &nbsp;·&nbsp;
                  <span style={{ fontWeight: '700', color: '#ffffff' }}>{users.length}</span> total
                </span>
              </div>
            </header>

            <div className="card">
              <div className="table-wrapper">
                <table>
                  <thead>
                    <tr>
                      <th>Status</th>
                      <th>Full Name</th>
                      <th>Email</th>
                      <th>Mobile Number</th>
                      <th>Delivery Address</th>
                      <th>Unique UID</th>
                      <th>Actions</th>
                    </tr>
                  </thead>
                  <tbody>
                    {users.length === 0 ? (
                      <tr>
                        <td colSpan="7" style={{ textAlign: 'center', color: '#78716c', padding: '36px' }}>
                          No users registered yet.
                        </td>
                      </tr>
                    ) : (
                      users.map(user => (
                        <tr key={user.id}>
                          <td>
                            <span style={{
                              display: 'inline-flex', alignItems: 'center', gap: '6px',
                              padding: '4px 10px', borderRadius: '20px', fontSize: '11px', fontWeight: '700',
                              background: user.isOnline ? 'rgba(34,197,94,0.1)' : 'rgba(120,113,108,0.1)',
                              color: user.isOnline ? '#22c55e' : '#78716c',
                              border: `1px solid ${user.isOnline ? 'rgba(34,197,94,0.25)' : 'rgba(120,113,108,0.25)'}`
                            }}>
                              <span style={{ width: '6px', height: '6px', borderRadius: '50%', background: user.isOnline ? '#22c55e' : '#78716c', display: 'inline-block' }} />
                              {user.isOnline ? 'Online' : 'Offline'}
                            </span>
                          </td>
                          <td style={{ fontWeight: '600', color: '#ffffff' }}>{user.name}</td>
                          <td>{user.email}</td>
                          <td>{user.phoneNumber || 'Not provided'}</td>
                          <td style={{ maxWidth: '240px', wordBreak: 'break-word' }}>{user.address || 'Not provided'}</td>
                          <td style={{ fontFamily: 'monospace', fontSize: '12px', color: '#78716c' }}>{user.uid}</td>
                          <td>
                            <button 
                              className="btn btn-danger" 
                              style={{ padding: '6px 10px', borderRadius: '8px', fontSize: '12px' }}
                              onClick={() => handleDeleteUser(user.id, user.name, user.email)}
                            >
                              <TrashIcon /> Delete
                            </button>
                          </td>
                        </tr>
                      ))
                    )}
                  </tbody>
                </table>
              </div>
            </div>
          </div>
        )}

        {/* Promo Offers Tab */}
        {activeTab === 'offers' && (
          <div className="animated-fade-in">
            <header className="header">
              <div className="header-title">
                <h1>Promo Offers Manager</h1>
                <p>Upload and manage banner carousel slides displayed on the mobile homepage</p>
              </div>
              <button className="btn" onClick={() => setShowOfferModal(true)}>
                <PlusIcon /> Add Promo Offer
              </button>
            </header>

            <div className="products-grid">
              {offers.length === 0 ? (
                <div className="card" style={{ gridColumn: '1 / -1', textAlign: 'center', padding: '48px', color: '#78716c' }}>
                  <p style={{ fontSize: '18px', margin: '0 0 16px 0' }}>No active promo banners found.</p>
                  <button className="btn" onClick={() => setShowOfferModal(true)}>Add Promo Offer</button>
                </div>
              ) : (
                offers.map(offer => (
                  <div key={offer.id} className="card product-card" style={{ minHeight: 'auto' }}>
                    {offer.image ? (
                      <img src={offer.image} className="product-img" alt={offer.title} style={{ height: '160px', objectFit: 'cover' }} />
                    ) : (
                      <div className="product-no-img"><CameraIcon /></div>
                    )}
                    <div className="product-info" style={{ padding: '0 0 8px 0', marginTop: '12px' }}>
                      <h3 style={{ fontSize: '16px', margin: '0 0 12px 0' }}>{offer.title || 'Promo Banner'}</h3>
                      <button 
                        className="btn btn-danger" 
                        style={{ width: '100%', padding: '8px 12px', fontSize: '12px' }} 
                        onClick={() => handleDeleteOffer(offer.id, offer.title)}
                      >
                        <TrashIcon /> Delete Banner
                      </button>
                    </div>
                  </div>
                ))
              )}
            </div>
          </div>
        )}

        {/* Support Inbox Tab */}
        {activeTab === 'support' && (
          <div className="animated-fade-in">
            <header className="header">
              <div className="header-title">
                <h1>Support Tickets Inbox</h1>
                <p>Review customer complaints, support requests, and update their resolution status in real time</p>
              </div>
            </header>

            {/* Support Filter Bar */}
            <div style={{ display: 'flex', gap: '8px', marginBottom: '24px', flexWrap: 'wrap', alignItems: 'center' }}>
              <span style={{ fontSize: '13px', fontWeight: '600', color: '#78716c', marginRight: '8px' }}>Filter Status:</span>
              {['All', 'Pending', 'In Progress', 'Resolved'].map(status => (
                <button 
                  key={status} 
                  className={`btn btn-secondary ${supportFilter === status ? 'active' : ''}`}
                  style={{ padding: '6px 14px', borderRadius: '20px', fontSize: '12px' }}
                  onClick={() => setSupportFilter(status)}
                >
                  {status}
                </button>
              ))}
            </div>

            {/* Support Split Screen Layout */}
            <div style={{ display: 'grid', gridTemplateColumns: '1.2fr 1.8fr', gap: '32px', alignItems: 'start' }}>
              {/* Left Side: Ticket List */}
              <div className="card" style={{ padding: '16px', maxHeight: '70vh', overflowY: 'auto' }}>
                <h3 style={{ margin: '0 0 16px 8px', fontSize: '16px', fontWeight: '700' }}>Tickets List</h3>
                <div style={{ display: 'flex', flexDirection: 'column', gap: '12px' }}>
                  {(() => {
                    const filteredEnquiries = supportFilter === 'All' 
                      ? enquiries 
                      : enquiries.filter(e => e.status === supportFilter);

                    if (filteredEnquiries.length === 0) {
                      return (
                        <p style={{ textAlign: 'center', color: '#78716c', padding: '24px', fontSize: '14px', margin: 0 }}>
                          No tickets found.
                        </p>
                      );
                    }

                    return filteredEnquiries.map(enq => {
                      const isSelected = selectedEnquiry && selectedEnquiry.id === enq.id;
                      const dateStr = enq.timestamp ? new Date(enq.timestamp).toLocaleString(undefined, {
                        month: 'short', day: 'numeric', hour: '2-digit', minute: '2-digit'
                      }) : 'Unknown date';

                      const statusColor = enq.status === 'Resolved' ? '#22c55e' : enq.status === 'In Progress' ? '#3b82f6' : '#f59e0b';
                      const statusBg = enq.status === 'Resolved' ? 'rgba(34,197,94,0.08)' : enq.status === 'In Progress' ? 'rgba(59,130,246,0.08)' : 'rgba(245,158,11,0.08)';

                      return (
                        <div 
                          key={enq.id}
                          className="animated-fade-in"
                          style={{
                            padding: '16px',
                            borderRadius: '12px',
                            background: isSelected ? 'rgba(245, 158, 11, 0.08)' : 'rgba(255, 255, 255, 0.02)',
                            border: isSelected ? '1px solid #f59e0b' : '1px solid rgba(255, 255, 255, 0.05)',
                            cursor: 'pointer',
                            transition: 'all 0.2s ease',
                          }}
                          onClick={() => setSelectedEnquiry(enq)}
                        >
                          <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '8px' }}>
                            <span className="badge" style={{ 
                              background: enq.type === 'Complaint' ? 'rgba(239, 68, 68, 0.1)' : 'rgba(59, 130, 246, 0.1)', 
                              color: enq.type === 'Complaint' ? '#ef4444' : '#3b82f6',
                              fontSize: '10px'
                            }}>
                              {enq.type}
                            </span>
                            <span style={{ fontSize: '11px', color: '#78716c' }}>{dateStr}</span>
                          </div>
                          <h4 style={{ margin: '0 0 6px 0', fontSize: '14px', fontWeight: '700', color: '#ffffff' }}>{enq.subject}</h4>
                          <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginTop: '12px' }}>
                            <span style={{ fontSize: '12px', color: '#a8a29e' }}>By: {enq.userName}</span>
                            <span className="badge" style={{ background: statusBg, color: statusColor, borderColor: statusColor, border: '1px solid', fontSize: '9px', textTransform: 'none' }}>
                              {enq.status}
                            </span>
                          </div>
                        </div>
                      );
                    });
                  })()}
                </div>
              </div>

              {/* Right Side: Ticket Details */}
              <div className="card" style={{ minHeight: '400px', display: 'flex', flexDirection: 'column' }}>
                {selectedEnquiry ? (
                  <div className="animated-fade-in" style={{ display: 'flex', flexDirection: 'column', height: '100%', gap: '16px' }}>
                    <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'start', borderBottom: '1px solid rgba(255,255,255,0.05)', paddingBottom: '16px' }}>
                      <div>
                        <span className="badge" style={{ 
                          background: selectedEnquiry.type === 'Complaint' ? 'rgba(239, 68, 68, 0.1)' : 'rgba(59, 130, 246, 0.1)', 
                          color: selectedEnquiry.type === 'Complaint' ? '#ef4444' : '#3b82f6',
                          marginBottom: '8px',
                          display: 'inline-block'
                        }}>
                          {selectedEnquiry.type}
                        </span>
                        <h2 style={{ margin: '0 0 4px 0', fontSize: '20px', fontWeight: '800', color: '#ffffff' }}>{selectedEnquiry.subject}</h2>
                        <p style={{ margin: 0, color: '#78716c', fontSize: '12px' }}>
                          Ticket ID: <span style={{ fontFamily: 'monospace' }}>{selectedEnquiry.id}</span> | Submitted: {new Date(selectedEnquiry.timestamp).toLocaleString()}
                        </p>
                      </div>
                      
                      <div style={{ display: 'flex', flexDirection: 'column', alignItems: 'flex-end', gap: '6px' }}>
                        <span style={{ fontSize: '11px', fontWeight: '600', color: '#78716c' }}>Current Status:</span>
                        <span className="badge" style={{ 
                          background: selectedEnquiry.status === 'Resolved' ? 'rgba(34,197,94,0.1)' : selectedEnquiry.status === 'In Progress' ? 'rgba(59,130,246,0.1)' : 'rgba(245,158,11,0.1)', 
                          color: selectedEnquiry.status === 'Resolved' ? '#22c55e' : selectedEnquiry.status === 'In Progress' ? '#3b82f6' : '#f59e0b',
                          border: '1px solid',
                          fontSize: '11px', 
                          textTransform: 'none'
                        }}>
                          {selectedEnquiry.status}
                        </span>
                      </div>
                    </div>

                    <div style={{ background: 'rgba(255,255,255,0.02)', padding: '16px', borderRadius: '12px', border: '1px solid rgba(255,255,255,0.05)' }}>
                      <h4 style={{ margin: '0 0 8px 0', color: '#a8a29e', fontSize: '12px', fontWeight: '600' }}>Message Details:</h4>
                      <p style={{ margin: 0, color: '#ffffff', fontSize: '14px', whiteSpace: 'pre-wrap', lineHeight: '1.6' }}>{selectedEnquiry.message}</p>
                    </div>

                    {selectedEnquiry.audio && (
                      <div style={{ background: 'rgba(245, 158, 11, 0.04)', padding: '16px', borderRadius: '12px', border: '1px dashed rgba(245, 158, 11, 0.2)', display: 'flex', flexDirection: 'column', gap: '8px' }}>
                        <h4 style={{ margin: 0, color: '#f59e0b', fontSize: '12px', fontWeight: '600', display: 'flex', alignItems: 'center', gap: '6px' }}>
                          <span>🎤</span> Voice Description Attachment:
                        </h4>
                        <audio src={selectedEnquiry.audio} controls style={{ width: '100%', outline: 'none' }} />
                      </div>
                    )}


                    <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: '16px', background: 'rgba(0,0,0,0.15)', padding: '16px', borderRadius: '12px' }}>
                      <div>
                        <span style={{ display: 'block', fontSize: '11px', color: '#78716c', fontWeight: '600' }}>Customer Name:</span>
                        <span style={{ fontSize: '14px', color: '#ffffff', fontWeight: '700' }}>{selectedEnquiry.userName}</span>
                      </div>
                      <div>
                        <span style={{ display: 'block', fontSize: '11px', color: '#78716c', fontWeight: '600' }}>Customer Email:</span>
                        <span style={{ fontSize: '14px', color: '#ffffff', fontWeight: '700' }}>{selectedEnquiry.userEmail}</span>
                      </div>
                      <div style={{ gridColumn: '1 / -1' }}>
                        <span style={{ display: 'block', fontSize: '11px', color: '#78716c', fontWeight: '600' }}>User ID:</span>
                        <span style={{ fontSize: '12px', color: '#a8a29e', fontFamily: 'monospace' }}>{selectedEnquiry.uid}</span>
                      </div>
                    </div>

                    <div style={{ marginTop: 'auto', borderTop: '1px solid rgba(255,255,255,0.05)', paddingTop: '20px' }}>
                      <h4 style={{ margin: '0 0 12px 0', color: '#a8a29e', fontSize: '13px', fontWeight: '600' }}>Update Resolution Status:</h4>
                      <div style={{ display: 'flex', gap: '12px' }}>
                        <button 
                          className="btn btn-secondary" 
                          style={{ 
                            flex: 1, 
                            background: selectedEnquiry.status === 'Pending' ? '#f59e0b' : 'rgba(255,255,255,0.03)',
                            color: selectedEnquiry.status === 'Pending' ? '#0c0a09' : '#ffffff',
                            borderColor: selectedEnquiry.status === 'Pending' ? '#f59e0b' : 'rgba(255,255,255,0.1)'
                          }}
                          onClick={() => handleUpdateEnquiryStatus(selectedEnquiry.id, 'Pending')}
                        >
                          Pending
                        </button>
                        <button 
                          className="btn btn-secondary" 
                          style={{ 
                            flex: 1, 
                            background: selectedEnquiry.status === 'In Progress' ? '#3b82f6' : 'rgba(255,255,255,0.03)',
                            color: selectedEnquiry.status === 'In Progress' ? '#ffffff' : '#ffffff',
                            borderColor: selectedEnquiry.status === 'In Progress' ? '#3b82f6' : 'rgba(255,255,255,0.1)'
                          }}
                          onClick={() => handleUpdateEnquiryStatus(selectedEnquiry.id, 'In Progress')}
                        >
                          In Progress
                        </button>
                        <button 
                          className="btn btn-secondary" 
                          style={{ 
                            flex: 1, 
                            background: selectedEnquiry.status === 'Resolved' ? '#22c55e' : 'rgba(255,255,255,0.03)',
                            color: selectedEnquiry.status === 'Resolved' ? '#ffffff' : '#ffffff',
                            borderColor: selectedEnquiry.status === 'Resolved' ? '#22c55e' : 'rgba(255,255,255,0.1)'
                          }}
                          onClick={() => handleUpdateEnquiryStatus(selectedEnquiry.id, 'Resolved')}
                        >
                          Resolved
                        </button>
                      </div>
                    </div>
                  </div>
                ) : (
                  <div style={{ display: 'flex', flexDirection: 'column', alignItems: 'center', justifyContent: 'center', height: '100%', flex: 1, color: '#78716c' }}>
                    <SupportIcon style={{ width: '48px', height: '48px', marginBottom: '16px', opacity: 0.3 }} />
                    <p style={{ margin: 0, fontSize: '15px', fontWeight: '500' }}>Select a ticket from the list to view details</p>
                  </div>
                )}
              </div>
            </div>
          </div>
        )}

        {/* System Logs Tab */}
        {activeTab === 'logs' && (
          <div className="animated-fade-in">
            <header className="header">
              <div className="header-title">
                <h1>System Logs</h1>
                <p>Track server-side actions and administrative operations in real-time</p>
              </div>
            </header>

            <div className="card">
              <div className="table-wrapper">
                <table>
                  <thead>
                    <tr>
                      <th>Activity</th>
                      <th>Details</th>
                      <th>Type</th>
                      <th>Timestamp</th>
                    </tr>
                  </thead>
                  <tbody>
                    {systemLogs.length === 0 ? (
                      <tr>
                        <td colSpan="4" style={{ textAlign: 'center', color: '#78716c', padding: '24px' }}>
                          No logs recorded yet.
                        </td>
                      </tr>
                    ) : (
                      systemLogs.map(log => (
                        <tr key={log.id}>
                          <td><strong>{log.title}</strong></td>
                          <td>{log.details}</td>
                          <td>
                            <span className={`badge ${
                              log.type === 'product_add' ? 'badge-success' :
                              log.type === 'user_delete' ? 'badge-danger' :
                              log.type === 'product_delete' ? 'badge-danger' :
                              'badge-info'
                            }`}>
                              {log.type}
                            </span>
                          </td>
                          <td style={{ color: '#a8a29e' }}>
                            {new Date(log.timestamp).toLocaleString()}
                          </td>
                        </tr>
                      ))
                    )}
                  </tbody>
                </table>
              </div>
            </div>
          </div>
        )}

        {/* Login Monitor Tab */}
        {activeTab === 'login_monitor' && (
          <div className="animated-fade-in">
            <header className="header">
              <div className="header-title">
                <h1>Login Monitor</h1>
                <p>Real-time authentication events and active sessions — updates automatically</p>
              </div>
              <div style={{ display: 'flex', alignItems: 'center', gap: '8px', background: 'rgba(34,197,94,0.08)', border: '1px solid rgba(34,197,94,0.2)', borderRadius: '12px', padding: '8px 16px' }}>
                <span style={{ width: '8px', height: '8px', borderRadius: '50%', background: '#22c55e', display: 'inline-block', boxShadow: '0 0 8px #22c55e', animation: 'pulse 2s infinite' }} />
                <span style={{ fontSize: '13px', fontWeight: '600', color: '#22c55e' }}>Live Listening</span>
              </div>
            </header>

            {/* Sub-tab switcher */}
            <div style={{ display: 'flex', gap: '8px', marginBottom: '28px' }}>
              {[['feed', '📡 Login Feed'], ['active', '🟢 Active Users']].map(([key, label]) => (
                <button
                  key={key}
                  className={`btn ${loginMonitorSubTab === key ? '' : 'btn-secondary'}`}
                  style={{ padding: '8px 20px', borderRadius: '20px', fontSize: '13px', fontWeight: '700' }}
                  onClick={() => setLoginMonitorSubTab(key)}
                >
                  {label}
                </button>
              ))}
            </div>

            {/* LOGIN FEED sub-tab */}
            {loginMonitorSubTab === 'feed' && (
              <div className="card" style={{ padding: '0', overflow: 'hidden' }}>
                <div style={{ padding: '16px 24px', borderBottom: '1px solid rgba(255,255,255,0.05)', display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
                  <h3 style={{ margin: 0, fontSize: '16px', fontWeight: '700' }}>Authentication Event Feed</h3>
                  <span style={{ fontSize: '12px', color: '#78716c' }}>{loginActivity.length} total events</span>
                </div>
                {loginActivity.length === 0 ? (
                  <div style={{ padding: '48px', textAlign: 'center', color: '#78716c' }}>
                    <p style={{ margin: 0, fontSize: '15px' }}>No login events recorded yet.</p>
                    <p style={{ margin: '8px 0 0', fontSize: '13px' }}>Events will appear here when users log in or out of the app.</p>
                  </div>
                ) : (
                  <div style={{ maxHeight: '65vh', overflowY: 'auto' }}>
                    {loginActivity.map((event, idx) => {
                      const isLogin = event.event === 'login';
                      const isRegister = event.event === 'register';
                      const isLogout = event.event === 'logout';
                      const iconEmoji = isRegister ? '✨' : isLogin ? '🔐' : '🚪';
                      const bgColor = isRegister ? 'rgba(139,92,246,0.06)' : isLogin ? 'rgba(34,197,94,0.06)' : 'rgba(239,68,68,0.06)';
                      const borderColor = isRegister ? 'rgba(139,92,246,0.15)' : isLogin ? 'rgba(34,197,94,0.15)' : 'rgba(239,68,68,0.15)';
                      const badgeColor = isRegister ? '#a78bfa' : isLogin ? '#22c55e' : '#ef4444';
                      const badgeBg = isRegister ? 'rgba(139,92,246,0.1)' : isLogin ? 'rgba(34,197,94,0.1)' : 'rgba(239,68,68,0.1)';
                      const dateStr = event.timestamp ? new Date(event.timestamp).toLocaleString(undefined, {
                        month: 'short', day: 'numeric', year: 'numeric', hour: '2-digit', minute: '2-digit', second: '2-digit'
                      }) : '';
                      const isRecent = event.timestamp && (Date.now() - event.timestamp) < 60000;

                      return (
                        <div key={event.id} className="animated-fade-in" style={{
                          display: 'flex', alignItems: 'center', gap: '16px',
                          padding: '14px 24px',
                          borderBottom: '1px solid rgba(255,255,255,0.04)',
                          background: bgColor,
                          borderLeft: `3px solid ${borderColor}`,
                          transition: 'background 0.3s ease'
                        }}>
                          <div style={{ fontSize: '22px', flexShrink: 0 }}>{iconEmoji}</div>
                          <div style={{ flex: 1, minWidth: 0 }}>
                            <div style={{ display: 'flex', alignItems: 'center', gap: '10px', marginBottom: '4px' }}>
                              <span style={{ fontWeight: '700', fontSize: '14px', color: '#ffffff' }}>{event.name || event.email}</span>
                              {isRecent && (
                                <span style={{ fontSize: '10px', background: '#22c55e', color: '#000', padding: '2px 6px', borderRadius: '4px', fontWeight: '800', letterSpacing: '0.05em' }}>JUST NOW</span>
                              )}
                            </div>
                            <div style={{ fontSize: '12px', color: '#a8a29e' }}>
                              {event.email} &nbsp;·&nbsp; {event.device || 'Unknown device'}
                            </div>
                          </div>
                          <div style={{ display: 'flex', flexDirection: 'column', alignItems: 'flex-end', gap: '6px', flexShrink: 0 }}>
                            <span style={{ background: badgeBg, color: badgeColor, padding: '3px 10px', borderRadius: '20px', fontSize: '11px', fontWeight: '700', textTransform: 'uppercase', letterSpacing: '0.05em' }}>
                              {event.event}
                            </span>
                            <span style={{ fontSize: '11px', color: '#78716c' }}>{dateStr}</span>
                          </div>
                        </div>
                      );
                    })}
                  </div>
                )}
              </div>
            )}

            {/* ACTIVE USERS sub-tab */}
            {loginMonitorSubTab === 'active' && (() => {
              const onlineUsers = users.filter(u => u.isOnline === true);
              const offlineUsers = users.filter(u => u.isOnline !== true);
              return (
                <div style={{ display: 'flex', flexDirection: 'column', gap: '24px' }}>
                  <div className="card">
                    <div style={{ padding: '16px 24px', borderBottom: '1px solid rgba(255,255,255,0.05)', display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
                      <h3 style={{ margin: 0, fontSize: '16px', fontWeight: '700', display: 'flex', alignItems: 'center', gap: '10px' }}>
                        <span style={{ width: '10px', height: '10px', borderRadius: '50%', background: '#22c55e', display: 'inline-block', boxShadow: '0 0 8px #22c55e' }} />
                        Currently Online
                      </h3>
                      <span style={{ fontSize: '13px', fontWeight: '700', color: '#22c55e' }}>{onlineUsers.length} user{onlineUsers.length !== 1 ? 's' : ''}</span>
                    </div>
                    {onlineUsers.length === 0 ? (
                      <div style={{ padding: '32px', textAlign: 'center', color: '#78716c' }}>
                        <p style={{ margin: 0 }}>No users are currently online.</p>
                        <p style={{ margin: '8px 0 0', fontSize: '13px' }}>Online status updates automatically when users log in from the app.</p>
                      </div>
                    ) : (
                      <div style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fill, minmax(280px, 1fr))', gap: '16px', padding: '20px' }}>
                        {onlineUsers.map(user => (
                          <div key={user.id} style={{ background: 'rgba(34,197,94,0.05)', border: '1px solid rgba(34,197,94,0.15)', borderRadius: '14px', padding: '16px 20px', display: 'flex', alignItems: 'center', gap: '14px' }}>
                            <div style={{ width: '44px', height: '44px', borderRadius: '50%', background: 'linear-gradient(135deg, #22c55e, #16a34a)', display: 'flex', alignItems: 'center', justifyContent: 'center', fontSize: '18px', fontWeight: '800', color: '#000', flexShrink: 0 }}>
                              {(user.name || 'U').charAt(0).toUpperCase()}
                            </div>
                            <div style={{ minWidth: 0 }}>
                              <div style={{ fontWeight: '700', fontSize: '14px', color: '#ffffff', marginBottom: '2px', overflow: 'hidden', textOverflow: 'ellipsis', whiteSpace: 'nowrap' }}>{user.name}</div>
                              <div style={{ fontSize: '12px', color: '#a8a29e', overflow: 'hidden', textOverflow: 'ellipsis', whiteSpace: 'nowrap' }}>{user.email}</div>
                              {user.lastSeen && (
                                <div style={{ fontSize: '11px', color: '#22c55e', marginTop: '4px' }}>Active since {new Date(user.lastSeen).toLocaleTimeString([], {hour: '2-digit', minute: '2-digit'})}</div>
                              )}
                            </div>
                          </div>
                        ))}
                      </div>
                    )}
                  </div>

                  {offlineUsers.length > 0 && (
                    <div className="card">
                      <div style={{ padding: '16px 24px', borderBottom: '1px solid rgba(255,255,255,0.05)', display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
                        <h3 style={{ margin: 0, fontSize: '16px', fontWeight: '700', display: 'flex', alignItems: 'center', gap: '10px' }}>
                          <span style={{ width: '10px', height: '10px', borderRadius: '50%', background: '#78716c', display: 'inline-block' }} />
                          Offline Users
                        </h3>
                        <span style={{ fontSize: '13px', fontWeight: '600', color: '#78716c' }}>{offlineUsers.length} user{offlineUsers.length !== 1 ? 's' : ''}</span>
                      </div>
                      <div className="table-wrapper">
                        <table>
                          <thead>
                            <tr>
                              <th>Name</th>
                              <th>Email</th>
                              <th>Last Seen</th>
                            </tr>
                          </thead>
                          <tbody>
                            {offlineUsers.map(user => (
                              <tr key={user.id}>
                                <td style={{ fontWeight: '600', color: '#ffffff' }}>{user.name}</td>
                                <td style={{ color: '#a8a29e' }}>{user.email}</td>
                                <td style={{ color: '#78716c', fontSize: '12px' }}>
                                  {user.lastSeen ? new Date(user.lastSeen).toLocaleString(undefined, { month: 'short', day: 'numeric', hour: '2-digit', minute: '2-digit' }) : 'Never'}
                                </td>
                              </tr>
                            ))}
                          </tbody>
                        </table>
                      </div>
                    </div>
                  )}
                </div>
              );
            })()}
          </div>
        )}

      </main>

      {/* Add/Edit Product Modal */}
      {showModal && (
        <div className="modal-overlay">
          <div className="card modal-content">
            <div className="modal-header">
              <h2>{editingProduct ? 'Edit Product' : 'Add New Product'}</h2>
              <button className="close-btn" onClick={() => setShowModal(false)}>&times;</button>
            </div>
            
            <form onSubmit={handleSubmitProduct}>
              <div className="form-group">
                <label>Product Name</label>
                <input 
                  type="text" 
                  className="form-control" 
                  placeholder="e.g. 100Ah Lithium Solar Battery"
                  value={formName}
                  onChange={(e) => setFormName(e.target.value)}
                  required 
                />
              </div>

              <div className="form-group">
                <label>Description</label>
                <textarea 
                  className="form-control" 
                  rows="3" 
                  placeholder="Provide product details, compatibility..."
                  value={formDesc}
                  onChange={(e) => setFormDesc(e.target.value)}
                />
              </div>

              <div className="form-row">
                <div className="form-group">
                  <label>Price (₹)</label>
                  <input 
                    type="number" 
                    step="0.01" 
                    className="form-control" 
                    placeholder="25000.00"
                    value={formPrice}
                    onChange={(e) => setFormPrice(e.target.value)}
                    required 
                  />
                </div>
                <div className="form-group">
                  <label>Stock Quantity</label>
                  <input 
                    type="number" 
                    className="form-control" 
                    placeholder="10"
                    value={formStock}
                    onChange={(e) => setFormStock(e.target.value)}
                    required 
                  />
                </div>
              </div>

              {/* Product Category Select */}
              <div className="form-group">
                <label>Category</label>
                <select 
                  className="form-control" 
                  style={{ background: '#1c1917', color: '#ffffff' }}
                  value={formCategory}
                  onChange={(e) => setFormCategory(e.target.value)}
                >
                  {predefinedCategories.map(cat => (
                    <option key={cat} value={cat}>{cat}</option>
                  ))}
                  <option value="Other">Other (Write Custom Category)</option>
                </select>
              </div>

              {/* Custom Category Input */}
              {formCategory === 'Other' && (
                <div className="form-group animated-fade-in">
                  <label>Custom Category Name</label>
                  <input 
                    type="text" 
                    className="form-control" 
                    placeholder="e.g. Water Filters, Cables, Accessories"
                    value={customCategory}
                    onChange={(e) => setCustomCategory(e.target.value)}
                    required 
                  />
                </div>
              )}

              <div className="form-group">
                <label>Specifications / Properties</label>
                <input 
                  type="text" 
                  className="form-control" 
                  placeholder="e.g. 12V, Deep Cycle, Weight: 12kg"
                  value={formProps}
                  onChange={(e) => setFormProps(e.target.value)}
                />
              </div>

              <div className="form-group">
                <label>Product Images Gallery</label>
                
                {/* Images List */}
                {formImages.length > 0 && (
                  <div style={{ display: 'flex', gap: '8px', flexWrap: 'wrap', marginBottom: '12px' }}>
                    {formImages.map((img, idx) => (
                      <div key={idx} style={{ position: 'relative', width: '80px', height: '80px', borderRadius: '8px', border: '1px solid rgba(255,255,255,0.1)', overflow: 'hidden' }}>
                        <img src={img} style={{ width: '100%', height: '100%', objectFit: 'cover' }} alt="Gallery preview" />
                        <button 
                          type="button" 
                          onClick={() => setFormImages(prev => prev.filter((_, i) => i !== idx))}
                          style={{ 
                            position: 'absolute', 
                            top: '2px', 
                            right: '2px', 
                            background: 'rgba(239, 68, 68, 0.85)', 
                            color: 'white', 
                            border: 'none', 
                            borderRadius: '50%', 
                            width: '18px', 
                            height: '18px', 
                            display: 'flex', 
                            alignItems: 'center', 
                            justifyContent: 'center', 
                            fontSize: '10px', 
                            fontWeight: 'bold', 
                            cursor: 'pointer' 
                          }}
                        >
                          &times;
                        </button>
                        {idx === 0 && (
                          <div style={{ position: 'absolute', bottom: 0, left: 0, right: 0, background: 'rgba(245, 158, 11, 0.85)', color: '#000000', fontSize: '9px', fontWeight: 'bold', textAlign: 'center', padding: '1px 0' }}>
                            THUMBNAIL
                          </div>
                        )}
                      </div>
                    ))}
                  </div>
                )}

                <div className="file-upload-wrapper">
                  <span>Click to Upload Product Images (Multi-select enabled)</span>
                  <input 
                    type="file" 
                    accept="image/*"
                    multiple
                    onChange={handleImageUpload} 
                  />
                </div>
              </div>

              <div className="form-actions">
                <button type="button" className="btn btn-secondary" onClick={() => setShowModal(false)}>
                  Cancel
                </button>
                <button type="submit" className="btn">
                  {editingProduct ? 'Save Changes' : 'Add Product'}
                </button>
              </div>
            </form>
          </div>
        </div>
      )}

      {/* Add Promo Offer Modal */}
      {showOfferModal && (
        <div className="modal-overlay">
          <div className="card modal-content animated-fade-in">
            <div className="modal-header">
              <h2>Add Promo Offer Banner</h2>
              <button className="close-btn" onClick={() => setShowOfferModal(false)}>&times;</button>
            </div>
            
            <form onSubmit={handleSubmitOffer}>
              <div className="form-group">
                <label>Offer Title / Label</label>
                <input 
                  type="text" 
                  className="form-control" 
                  placeholder="e.g. Monsoon Special 20% Off"
                  value={offerTitle}
                  onChange={(e) => setOfferTitle(e.target.value)}
                />
              </div>

              <div className="form-group">
                <label>Banner Image</label>
                <div className="file-upload-wrapper">
                  <span>Click to Upload Promo Image (16:9 recommended)</span>
                  <input 
                    type="file" 
                    accept="image/*"
                    onChange={handleOfferImageUpload} 
                    required
                  />
                  {offerImage && (
                    <img 
                      src={offerImage} 
                      className="preview-uploaded-img" 
                      alt="Offer preview" 
                      style={{ width: '100%', height: 'auto', maxHeight: '160px', borderRadius: '8px', objectFit: 'cover', marginTop: '12px' }}
                    />
                  )}
                </div>
              </div>

              <div className="form-actions">
                <button type="button" className="btn btn-secondary" onClick={() => setShowOfferModal(false)}>
                  Cancel
                </button>
                <button type="submit" className="btn">
                  Upload Promo Offer
                </button>
              </div>
            </form>
          </div>
        </div>
      )}
    </div>
  );
}

export default App;
