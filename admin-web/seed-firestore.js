import { initializeApp } from "firebase/app";
import { getFirestore, collection, addDoc } from "firebase/firestore";

const firebaseConfig = {
  apiKey: "AIzaSyCEooKoSQdsM__Kpz7dww0zbyJSRewhjfg",
  authDomain: "sun-batteries.firebaseapp.com",
  projectId: "sun-batteries",
  storageBucket: "sun-batteries.firebasestorage.app",
  messagingSenderId: "1040343563231",
  appId: "1:1040343563231:web:db3864aa9c5123d"
};

const app = initializeApp(firebaseConfig);
const db = getFirestore(app);

// base64 visual representations for products
const imgBattery = "data:image/png;base64,iVBORw0KGgoAAAANSUhEUgAAAZAAAADIAQMAAAD6t8FFAAAABlBMVEV5ngD///+Q8wXyAAAAAnRSTlMAAQGU/XsAAAAwSURBVDhPY2BgYGCgAsYgDMKgAggQYGCgAsYgDMKgAggQYGCgAsYgDMKgAggQYGAAADG3AJ35c5J8AAAAAElFTkSuQmCC";
const imgInverter = "data:image/png;base64,iVBORw0KGgoAAAANSUhEUgAAAZAAAADIAQMAAAD6t8FFAAAABlBMVEU6gvr///9729VzAAAAAnRSTlMAAQGU/XsAAAAwSURBVDhPY2BgYGCgAsYgDMKgAggQYGCgAsYgDMKgAggQYGCgAsYgDMKgAggQYGAAADG3AJ35c5J8AAAAAElFTkSuQmCC";
const imgLithium = "data:image/png;base64,iVBORw0KGgoAAAANSUhEUgAAAZAAAADIAQMAAAD6t8FFAAAABlBMVEVwyIE///96U1g8AAAAAnRSTlMAAQGU/XsAAAAwSURBVDhPY2BgYGCgAsYgDMKgAggQYGCgAsYgDMKgAggQYGCgAsYgDMKgAggQYGAAADG3AJ35c5J8AAAAAElFTkSuQmCC";
const imgFilter = "data:image/png;base64,iVBORw0KGgoAAAANSUhEUgAAAZAAAADIAQMAAAD6t8FFAAAABlBMVEVyuZD///9e4l+sAAAAAnRSTlMAAQGU/XsAAAAwSURBVDhPY2BgYGCgAsYgDMKgAggQYGCgAsYgDMKgAggQYGCgAsYgDMKgAggQYGAAADG3AJ35c5J8AAAAAElFTkSuQmCC";
const imgSolar = "data:image/png;base64,iVBORw0KGgoAAAANSUhEUgAAAZAAAADIAQMAAAD6t8FFAAAABlBMVEVjaJH///8b9iUuAAAAAnRSTlMAAQGU/XsAAAAwSURBVDhPY2BgYGCgAsYgDMKgAggQYGCgAsYgDMKgAggQYGCgAsYgDMKgAggQYGAAADG3AJ35c5J8AAAAAElFTkSuQmCC";

const sampleProducts = [
  {
    name: "SunMax 150Ah Solar Tubular Battery",
    description: "Heavy-duty deep cycle tubular battery designed for long-lasting solar backup systems. Built to survive frequent outages.",
    price: 15499,
    properties: "12V, 150Ah, C10 Rated, Warranty: 60 Months, Weight: 52kg",
    stock: 15,
    category: "Battery",
    image: imgBattery
  },
  {
    name: "VoltSync 1100VA Pure Sine Wave Inverter",
    description: "Smart home UPS with intelligent charging algorithm and pure sine wave output. Safe for sensitive electronics.",
    price: 8299,
    properties: "1100VA, 12V DC Input, 220V AC Output, Efficiency: >85%",
    stock: 12,
    category: "Inverter",
    image: imgInverter
  },
  {
    name: "LithiumCell 24V 100Ah Storage Wall",
    description: "Next-gen Lithium Iron Phosphate (LiFePO4) solar storage pack. 10x longer cycle life than lead-acid.",
    price: 68000,
    properties: "25.6V, 100Ah, 2.5kWh Capacity, 4000+ Cycles, Weight: 28kg",
    stock: 4,
    category: "Li-ion Batteries",
    image: imgLithium
  },
  {
    name: "AquaPure Ro+UV+UF Copper Purifier",
    description: "Advanced 7-stage water purifier with mineral enrichment and active copper technology for pure, healthy water.",
    price: 12499,
    properties: "8 Litre Storage, RO Membrane: 75 GPD, UV LED Lamp, TDS controller",
    stock: 8,
    category: "Water Filters",
    image: imgFilter
  },
  {
    name: "SolarGrid 400W Monocrystalline Panel",
    description: "High efficiency monocrystalline PERC solar panels. Anti-reflective glass and rugged anodized aluminum frame.",
    price: 16500,
    properties: "400W Peak, Open Circuit Voltage: 48.9V, Efficiency: 20.4%, 25-Year Warranty",
    stock: 20,
    category: "Solar",
    image: imgSolar
  }
];

const sampleOffers = [
  {
    title: "Mega Monsoon Sale: 20% Off Batteries!",
    image: imgBattery
  },
  {
    title: "Go Solar Today: Free Installation on Li-ion Wall!",
    image: imgSolar
  }
];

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

async function runSeed() {
  console.log("🚀 Starting Firestore Seeding script...");
  try {
    for (const prod of sampleProducts) {
      await addDoc(collection(db, 'products'), prod);
      console.log(`   ✅ Seeded Product: ${prod.name}`);
    }
    for (const offer of sampleOffers) {
      await addDoc(collection(db, 'offers'), offer);
      console.log(`   ✅ Seeded Offer: ${offer.title}`);
    }
    for (const enq of sampleEnquiries) {
      await addDoc(collection(db, 'enquiries'), enq);
      console.log(`   ✅ Seeded Ticket: ${enq.subject}`);
    }
    console.log("\n🎉 Seeding completed successfully!");
    process.exit(0);
  } catch (err) {
    console.error("\n❌ Seeding failed with error:", err.message);
    console.log("\n💡 IMPORTANT: Make sure you have enabled Firestore Database in your Firebase Console!");
    console.log("Visit: https://console.firebase.google.com/project/sun-batteries/firestore");
    process.exit(1);
  }
}

runSeed();
