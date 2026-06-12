export const todayStats = {
  revenue: 2840,
  bookings: 18,
  occupancy: 72,
  newCustomers: 4,
  returningCustomers: 14,
};

export const aiInsights = [
  {
    id: "i1",
    title: "Wednesday 2–5 PM has 65% lower occupancy",
    body: "A targeted flash deal could fill 6–8 chairs and recover ~$420 in revenue.",
    action: "Create Flash Deal",
    tone: "primary" as const,
  },
  {
    id: "i2",
    title: "12 loyal customers haven't visited in 60+ days",
    body: "Send a personalised re-engagement message with a small loyalty reward.",
    action: "Send Campaign",
    tone: "accent" as const,
  },
  {
    id: "i3",
    title: "Top spenders missing from loyalty tier",
    body: "8 customers spent $400+ this quarter but aren't enrolled in a tier.",
    action: "Offer Loyalty Reward",
    tone: "secondary" as const,
  },
  {
    id: "i4",
    title: "Membership upsell opportunity",
    body: "Clients booking 2+ services/month are prime candidates for the Glow membership.",
    action: "Launch Membership Promo",
    tone: "primary" as const,
  },
];

export type BookingStatus = "Confirmed" | "Checked In" | "Completed" | "No-show" | "Cancelled";

export const recentBookings = [
  { id: "b1", customer: "Aaliyah Khan", service: "Balayage + Cut", stylist: "Maya", time: "9:30 AM", status: "Completed" as BookingStatus },
  { id: "b2", customer: "Sofia Romero", service: "Keratin Treatment", stylist: "Jules", time: "10:15 AM", status: "Checked In" as BookingStatus },
  { id: "b3", customer: "Hana Park", service: "Bridal Updo Trial", stylist: "Imani", time: "11:00 AM", status: "Confirmed" as BookingStatus },
  { id: "b4", customer: "Leila Hassan", service: "Root Touch-up", stylist: "Maya", time: "12:30 PM", status: "Confirmed" as BookingStatus },
  { id: "b5", customer: "Naomi Chen", service: "Deep Conditioning", stylist: "Jules", time: "1:45 PM", status: "Confirmed" as BookingStatus },
  { id: "b6", customer: "Priya Mehta", service: "Cut & Style", stylist: "Imani", time: "3:00 PM", status: "Confirmed" as BookingStatus },
  { id: "b7", customer: "Elena Rossi", service: "Color Correction", stylist: "Maya", time: "4:15 PM", status: "Confirmed" as BookingStatus },
  { id: "b8", customer: "Yuki Tanaka", service: "Olaplex Treatment", stylist: "Jules", time: "5:30 PM", status: "Cancelled" as BookingStatus },
];

export type Segment = "new" | "loyal" | "at-risk" | "lost";

export const customers = [
  { id: "c1", name: "Aaliyah Khan", contact: "aaliyah@mail.com", lastVisit: "2026-06-12", daysSince: 0, ltv: 1280, segment: "loyal" as Segment, preferences: ["Balayage", "Olaplex", "Cool tones"] },
  { id: "c2", name: "Sofia Romero", contact: "+1 555 0142", lastVisit: "2026-06-10", daysSince: 2, ltv: 980, segment: "loyal" as Segment, preferences: ["Keratin", "Long layers"] },
  { id: "c3", name: "Hana Park", contact: "hana.p@mail.com", lastVisit: "2026-05-29", daysSince: 14, ltv: 540, segment: "loyal" as Segment, preferences: ["Updos", "Bridal"] },
  { id: "c4", name: "Leila Hassan", contact: "+1 555 0188", lastVisit: "2026-05-21", daysSince: 22, ltv: 2140, segment: "loyal" as Segment, preferences: ["Color", "Deep treatments"] },
  { id: "c5", name: "Naomi Chen", contact: "naomi@mail.com", lastVisit: "2026-06-08", daysSince: 4, ltv: 320, segment: "new" as Segment, preferences: ["Cuts"] },
  { id: "c6", name: "Priya Mehta", contact: "+1 555 0163", lastVisit: "2026-04-02", daysSince: 71, ltv: 1640, segment: "at-risk" as Segment, preferences: ["Smoothing", "Long hair care"] },
  { id: "c7", name: "Elena Rossi", contact: "elena@mail.com", lastVisit: "2026-03-15", daysSince: 89, ltv: 880, segment: "at-risk" as Segment, preferences: ["Color correction", "Toner"] },
  { id: "c8", name: "Yuki Tanaka", contact: "+1 555 0117", lastVisit: "2025-11-04", daysSince: 220, ltv: 460, segment: "lost" as Segment, preferences: ["Olaplex"] },
  { id: "c9", name: "Maria Lopez", contact: "maria.l@mail.com", lastVisit: "2026-06-05", daysSince: 7, ltv: 220, segment: "new" as Segment, preferences: ["Blowouts"] },
  { id: "c10", name: "Fatima Al-Sayed", contact: "+1 555 0124", lastVisit: "2026-06-01", daysSince: 11, ltv: 3120, segment: "loyal" as Segment, preferences: ["Bridal", "Henna"] },
];

export const services = [
  { id: "s1", name: "Signature Cut & Style", price: 95, duration: 60, stylists: ["Maya", "Jules", "Imani"], active: true },
  { id: "s2", name: "Balayage", price: 240, duration: 180, stylists: ["Maya", "Imani"], active: true },
  { id: "s3", name: "Root Touch-up", price: 85, duration: 75, stylists: ["Maya", "Jules"], active: true },
  { id: "s4", name: "Keratin Treatment", price: 320, duration: 150, stylists: ["Jules"], active: true },
  { id: "s5", name: "Bridal Updo", price: 180, duration: 90, stylists: ["Imani"], active: true },
  { id: "s6", name: "Olaplex Add-on", price: 45, duration: 20, stylists: ["Maya", "Jules", "Imani"], active: true },
  { id: "s7", name: "Color Correction", price: 380, duration: 240, stylists: ["Maya"], active: false },
];

export const staff = [
  { id: "st1", name: "Maya Okafor", role: "Master Colorist", bio: "10 years in dimensional color, balayage specialist.", specialities: ["Balayage", "Color correction", "Lived-in color"], bookings: 142, revenue: 18420, rating: 4.9, schedule: { Mon: "9–6", Tue: "9–6", Wed: "Off", Thu: "11–8", Fri: "9–6", Sat: "9–4", Sun: "Off" } },
  { id: "st2", name: "Jules Bennett", role: "Senior Stylist", bio: "Texture & smoothing expert. Keratin certified.", specialities: ["Keratin", "Curly hair", "Precision cuts"], bookings: 128, revenue: 16230, rating: 4.8, schedule: { Mon: "10–7", Tue: "10–7", Wed: "10–7", Thu: "Off", Fri: "10–7", Sat: "9–4", Sun: "Off" } },
  { id: "st3", name: "Imani Wright", role: "Bridal Specialist", bio: "Editorial and bridal styling for over 200 weddings.", specialities: ["Updos", "Bridal", "Extensions"], bookings: 96, revenue: 14110, rating: 5.0, schedule: { Mon: "Off", Tue: "11–8", Wed: "11–8", Thu: "11–8", Fri: "9–6", Sat: "8–5", Sun: "10–4" } },
];

export const timeOff = [
  { id: "t1", staff: "Maya Okafor", from: "2026-06-20", to: "2026-06-23", reason: "Personal" },
  { id: "t2", staff: "Jules Bennett", from: "2026-07-04", to: "2026-07-04", reason: "Holiday" },
];

export const revenueDaily = Array.from({ length: 30 }, (_, i) => ({
  day: i + 1,
  revenue: 1800 + Math.round(Math.sin(i / 3) * 600 + Math.random() * 400),
}));

export const bookingTrend = Array.from({ length: 30 }, (_, i) => ({
  day: `D${i + 1}`,
  bookings: 12 + Math.round(Math.cos(i / 4) * 5 + Math.random() * 4),
}));

const hours = ["9a", "10a", "11a", "12p", "1p", "2p", "3p", "4p", "5p", "6p", "7p"];
const days = ["Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun"];
export const heatmap = days.map((d) => ({
  day: d,
  cells: hours.map((h) => ({
    hour: h,
    value: Math.round(Math.random() * 100),
  })),
}));
export const heatmapHours = hours;
export const heatmapDays = days;

export const underutilizedSlots = [
  { day: "Wed", time: "2–5 PM", occupancy: 35 },
  { day: "Tue", time: "11 AM–1 PM", occupancy: 42 },
  { day: "Thu", time: "3–5 PM", occupancy: 48 },
  { day: "Mon", time: "5–7 PM", occupancy: 49 },
];

export const cancellationReasons = [
  { reason: "Schedule conflict", value: 38 },
  { reason: "Feeling unwell", value: 22 },
  { reason: "Found cheaper option", value: 14 },
  { reason: "Travel", value: 16 },
  { reason: "No reason given", value: 10 },
];

export const flashDeals = [
  { id: "f1", slot: "Wed Jun 17 · 2–5 PM", discount: 25, status: "Active" as const, booked: 4, capacity: 8 },
  { id: "f2", slot: "Tue Jun 16 · 11 AM–1 PM", discount: 20, status: "Active" as const, booked: 2, capacity: 5 },
  { id: "f3", slot: "Mon Jun 8 · 5–7 PM", discount: 15, status: "Ended" as const, booked: 5, capacity: 5 },
  { id: "f4", slot: "Sat Jun 6 · 3–5 PM", discount: 20, status: "Ended" as const, booked: 6, capacity: 6 },
];

export const marketingTemplates = [
  {
    id: "m1",
    kind: "Flash Deal" as const,
    channel: "WhatsApp" as const,
    title: "Wednesday Glow-up",
    body: "Hi {name} ✨ We've opened a limited Wed 2–5 PM window with 25% off color & cuts. Tap to claim — only 4 chairs left!",
  },
  {
    id: "m2",
    kind: "Re-engagement" as const,
    channel: "SMS" as const,
    title: "We miss you",
    body: "Hey {name}, it's been a while! Here's $20 toward your next visit at Lumière. Book this week to redeem.",
  },
  {
    id: "m3",
    kind: "Promotion" as const,
    channel: "WhatsApp" as const,
    title: "Bridal Season",
    body: "{name}, bridal season is here 💍 Reserve a complimentary trial with Imani before slots close for July.",
  },
];
