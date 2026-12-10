package com.eventsphere.web;

/**
 * Warm, joyful, classic Indian entertainment BookMyShow-inspired Web Portal UI.
 * Customer-first 2-step flow: Event Guidelines & Age/Timings Popup -> Clear Seat Selection -> Snacks & Pay -> QR Pass.
 */
public final class WebPortalAssets {

    private WebPortalAssets() {}

    public static String buildIndexHtml() {
        return """
                <!DOCTYPE html>
                <html lang="en">
                <head>
                  <meta charset="UTF-8" />
                  <meta name="viewport" content="width=device-width, initial-scale=1.0" />
                  <title>EventSphere India • Movies, Plays, Concerts &amp; Live Events</title>
                  <style>
                """ + CSS + """
                  </style>
                </head>
                <body>
                  <header class="topbar">
                    <div class="brand-wrap">
                      <div class="logo-mark">🎟️</div>
                      <div>
                        <div class="logo-text">Event<span>Sphere</span></div>
                        <div class="logo-sub">MOVIES • DRAMA • CONCERTS • CRICKET • FESTS</div>
                      </div>
                    </div>

                    <div class="search-cluster">
                      <button class="city-pill" onclick="openCityModal()">📍 <span id="activeCityLabel">All Cities</span> ▾</button>
                      <input id="searchBox" class="search-input" placeholder="Search for Movies, Plays, Music Nights, Cricket..." oninput="loadEvents()" />
                    </div>

                    <nav class="nav-pills">
                      <button class="nav-btn active" id="nav-discover" onclick="switchTab('discover')">🎉 Explore Shows</button>
                      <button class="nav-btn" id="nav-passes" onclick="switchTab('passes')">🎟️ My Tickets</button>
                      <button class="nav-btn org-btn" id="nav-warroom" onclick="switchTab('warroom')">🏛️ Organizer &amp; OOP Lab</button>
                    </nav>
                  </header>

                  <main class="shell">
                    <!-- VIEW 1: CUSTOMER STOREFRONT -->
                    <section id="view-discover">
                      <div id="heroBanner" class="hero"></div>

                      <div class="filter-bar">
                        <div class="cat-pills" id="catPills">
                          <button class="cat-pill active" onclick="setCategoryFilter('ALL', this)">✨ All Shows</button>
                          <button class="cat-pill" onclick="setCategoryFilter('Movie Screening', this)">🎬 Movies</button>
                          <button class="cat-pill" onclick="setCategoryFilter('Drama & Theatre', this)">🎭 Drama &amp; Plays</button>
                          <button class="cat-pill" onclick="setCategoryFilter('Live Concert', this)">🎤 Music Concerts</button>
                          <button class="cat-pill" onclick="setCategoryFilter('Sports Match', this)">🏏 Cricket &amp; Sports</button>
                          <button class="cat-pill" onclick="setCategoryFilter('Tech Conference', this)">🎤 Summits</button>
                          <button class="cat-pill" onclick="setCategoryFilter('Hands-on Workshop', this)">🎨 Workshops</button>
                        </div>
                        <div class="user-switch">
                          <span class="muted">Booking as:</span>
                          <select id="participantSel" class="clean-select" onchange="if(currentEvent) refreshSeatOverlay()"></select>
                        </div>
                      </div>

                      <div class="poster-grid" id="eventsGrid"></div>
                    </section>

                    <!-- VIEW 2: MY TICKETS & GATE ENTRY -->
                    <section id="view-passes" class="hidden">
                      <div class="white-card" style="margin-bottom:20px;display:flex;justify-content:space-between;align-items:center;flex-wrap:wrap;gap:12px;">
                        <div>
                          <h2 style="margin:0 0 4px;">Entry Gate Ticket Scanner</h2>
                          <span class="muted">Enter any Booking ID (EVT-...) or Gate Token (CHK-...) to check in at the venue</span>
                        </div>
                        <div style="display:flex;gap:10px;align-items:center;">
                          <input id="gateToken" class="clean-input" placeholder="Enter CHK-... or EVT-..." style="width:230px;" />
                          <button class="btn-crimson" onclick="verifyGate()">Verify &amp; Check-In</button>
                        </div>
                      </div>
                      <div id="gateBanner"></div>
                      <div class="passes-grid" id="passesGrid"></div>
                    </section>

                    <!-- VIEW 3: ORGANIZER & JAVA OOP DEMO LAB -->
                    <section id="view-warroom" class="hidden">
                      <div class="war-kpis">
                        <div class="kpi-card"><span>TOTAL BOX OFFICE</span><strong id="kpiRev">₹0</strong></div>
                        <div class="kpi-card"><span>TICKETS ISSUED</span><strong id="kpiPasses" style="color:#0284c7;">0</strong></div>
                        <div class="kpi-card"><span>ACTIVE SHOWS</span><strong id="kpiShows" style="color:#d97706;">0</strong></div>
                        <div class="kpi-card"><span>WAITLIST QUEUE</span><strong id="kpiWait" style="color:#7c3aed;">0</strong></div>
                      </div>

                      <div class="war-grid">
                        <div class="white-card">
                          <div style="display:flex;justify-content:space-between;align-items:center;margin-bottom:12px;">
                            <h3 style="margin:0;">Show Occupancy &amp; Stress Test</h3>
                            <button class="btn-gold" onclick="runFlashSale()">⚡ Test 25-Buyer Rush</button>
                          </div>
                          <div id="chartsArea"></div>
                          <div id="flashSaleResult" class="notice-box hidden"></div>
                        </div>

                        <div class="white-card">
                          <div style="display:flex;justify-content:space-between;align-items:center;margin-bottom:10px;">
                            <h3 style="margin:0;">Java OOP &amp; Concurrency Audit Log</h3>
                            <span class="badge-green">● LIVE BACKEND</span>
                          </div>
                          <div id="oopStream" class="oop-console"></div>
                        </div>
                      </div>

                      <div class="war-grid" style="margin-top:18px;">
                        <div class="white-card">
                          <h3 style="margin-top:0;">Add New Show / Event</h3>
                          <div class="form-grid">
                            <select id="newEvKind" class="clean-select">
                              <option value="MOVIE">MovieScreeningEvent (Back Balcony Premium)</option>
                              <option value="DRAMA">DramaTheatreEvent (Back Balcony Premium)</option>
                              <option value="CONCERT">ConcertEvent (Front Stage VIP)</option>
                              <option value="SPORTS">SportsMatchEvent (Front Stand VIP)</option>
                              <option value="TECH_CONFERENCE">TechConferenceEvent</option>
                              <option value="WORKSHOP">WorkshopEvent</option>
                            </select>
                            <input id="newEvTitle" class="clean-input" placeholder="Show Title" value="Sufi & Folk Harmony Night" />
                            <input id="newEvCity" class="clean-input" placeholder="City" value="Bengaluru" />
                            <input id="newEvVenue" class="clean-input" placeholder="Venue" value="Chowdiah Memorial Hall" />
                            <input id="newEvPrice" class="clean-input" type="number" value="700" placeholder="Base Price ₹" />
                            <input id="newEvD1" class="clean-input" placeholder="Stage / Audi / Team A" value="Main Auditorium" />
                            <input id="newEvD2" class="clean-input" placeholder="Director / Format / Artist" value="Live Ensemble" />
                            <button class="btn-crimson" onclick="createShow()">+ Publish Show</button>
                          </div>
                        </div>

                        <div class="white-card">
                          <h3 style="margin-top:0;">Add New Customer / Member</h3>
                          <div class="form-grid">
                            <select id="newPType" class="clean-select">
                              <option value="STUDENT">Student (Academic Discount)</option>
                              <option value="VIP">VIP Member (Privilege Discount)</option>
                              <option value="GENERAL">General Customer</option>
                            </select>
                            <input id="newPName" class="clean-input" placeholder="Full Name" value="Priya Nair" />
                            <input id="newPEmail" class="clean-input" placeholder="Email" value="priya@campus.edu" />
                            <input id="newPExtra" class="clean-input" placeholder="College / VIP Tier" value="1st Year CSE" />
                            <button class="btn-dark" onclick="createParticipant()">+ Register Attendee</button>
                          </div>
                        </div>
                      </div>
                    </section>
                  </main>

                  <!-- STEP 1 MODAL: EVENT PREVIEW, TIMINGS, AGE RESTRICTIONS & SAFETY GUIDELINES -->
                  <div id="guidelinesModal" class="modal-backdrop hidden">
                    <div class="guide-card">
                      <div class="guide-top">
                        <img id="guidePoster" src="" alt="Event Poster" />
                        <div class="guide-info">
                          <div style="display:flex;justify-content:space-between;align-items:flex-start;">
                            <span id="guideBadge" class="badge-crimson">EVENT</span>
                            <button class="close-x" onclick="closeGuidelinesModal()">✕</button>
                          </div>
                          <h2 id="guideTitle" style="margin:8px 0 4px;">Event Title</h2>
                          <div id="guideVenue" class="muted" style="font-weight:600;"></div>
                          <p id="guideSummary" style="margin:8px 0 12px;color:#334155;font-size:14px;"></p>

                          <div class="guide-pills">
                            <span class="info-pill" id="guideAge">🔞 Age Restriction</span>
                            <span class="info-pill" id="guideDress">👔 Dress Code</span>
                          </div>
                        </div>
                      </div>

                      <div class="guide-sections">
                        <div class="guide-box">
                          <h4>🕒 Show Timings &amp; Select Slot</h4>
                          <div id="guideTimings" style="font-size:13.5px;color:#334155;margin-bottom:10px;"></div>
                          <div class="showtimes" id="guideShowtimes"></div>
                        </div>
                        <div class="guide-box">
                          <h4>🪑 Seating Layout &amp; Pricing Guide</h4>
                          <div id="guideSeatingRule" style="font-size:13.5px;color:#334155;"></div>
                        </div>
                        <div class="guide-box">
                          <h4>🪪 What You Must Carry</h4>
                          <div id="guideCarry" style="font-size:13.5px;color:#166534;"></div>
                        </div>
                        <div class="guide-box warn-box">
                          <h4>🚫 Safety Rules &amp; Not Allowed</h4>
                          <div id="guideProhibited" style="font-size:13.5px;color:#991b1b;"></div>
                        </div>
                      </div>

                      <div class="guide-footer">
                        <label style="display:flex;align-items:center;gap:8px;font-size:13px;color:#334155;cursor:pointer;">
                          <input type="checkbox" id="agreeGuidelines" checked /> I have read the age &amp; venue safety guidelines
                        </label>
                        <button class="btn-crimson" style="padding:12px 24px;font-size:14.5px;" onclick="proceedToSeats()">Accept &amp; Choose Seats →</button>
                      </div>
                    </div>
                  </div>

                  <!-- STEP 2 MODAL: CLEAR BOOKMYSHOW SEAT SELECTION -->
                  <div id="seatModal" class="modal-backdrop hidden">
                    <div class="seat-studio">
                      <div class="studio-head">
                        <div>
                          <span id="modalShowBadge" class="badge-crimson">SHOW</span>
                          <h2 id="modalShowTitle" style="margin:4px 0 2px;">Show Title</h2>
                          <div id="modalShowMeta" class="muted">Venue • City • Time</div>
                        </div>
                        <button class="close-x" onclick="closeSeatModal()">✕</button>
                      </div>

                      <div class="smart-bar">
                        <div class="smart-left">
                          <span style="font-weight:700;font-size:13px;">How many seats?</span>
                          <button class="chip" onclick="autoPickSeats(1)">1 Seat</button>
                          <button class="chip" onclick="autoPickSeats(2)">2 Best Seats</button>
                          <button class="chip" onclick="autoPickSeats(3)">3 Together</button>
                          <button class="chip" onclick="autoPickSeats(4)">4 Family Pack</button>
                        </div>
                        <div class="smart-right">
                          <span id="modalLockBadge" class="ttl-pill">Tap any green seat to select</span>
                          <button class="btn-gold-sm" onclick="joinWaitlistModal()">Join Waitlist (<span id="modalWaitCount">0</span>)</button>
                        </div>
                      </div>

                      <div class="screen-wrap">
                        <div class="cinema-screen"></div>
                        <div class="screen-caption" id="screenCaption">ALL EYES THIS WAY PLEASE</div>
                      </div>

                      <div id="auditoriumGrid" class="auditorium">Loading seats...</div>

                      <div class="seat-legend">
                        <span><i class="leg-box leg-avail"></i>Available</span>
                        <span><i class="leg-box leg-sel"></i>Selected</span>
                        <span><i class="leg-box leg-hold"></i>Held (Timer)</span>
                        <span><i class="leg-box leg-sold"></i>Sold Out</span>
                      </div>

                      <div class="sticky-checkout">
                        <div>
                          <div id="stickySeats" style="font-weight:800;font-size:15px;">No seats selected</div>
                          <div id="stickyPriceHint" class="muted">Tap seats above or pick 1–4 seats</div>
                        </div>
                        <div style="display:flex;gap:10px;align-items:center;">
                          <button class="btn-gold" onclick="holdSelected()">🔒 Hold Seats (90s)</button>
                          <button class="btn-crimson" onclick="openCheckoutDrawer()">Proceed to Pay →</button>
                        </div>
                      </div>
                    </div>
                  </div>

                  <!-- STEP 3 MODAL: SNACKS, PROMO & PAYMENT -->
                  <div id="checkoutModal" class="modal-backdrop hidden">
                    <div class="checkout-card">
                      <div style="display:flex;justify-content:space-between;align-items:center;">
                        <h2 style="margin:0;">Snacks &amp; Payment</h2>
                        <button class="close-x" onclick="closeCheckoutModal()">✕</button>
                      </div>
                      <div id="checkoutSummary" class="notice-box" style="margin-top:12px;"></div>

                      <div class="field-group">
                        <label>Ticket Experience</label>
                        <select id="catSel" class="clean-select">
                          <option value="EARLY_BIRD">Early Bird Saver (0.85x)</option>
                          <option value="REGULAR" selected>Standard Experience (1.0x)</option>
                          <option value="VIP">VIP Lounge Experience (1.65x)</option>
                          <option value="BACKSTAGE_PASS">Backstage / Meet &amp; Greet (2.4x)</option>
                        </select>
                      </div>

                      <div class="field-group">
                        <label>Grab a Bite (Optional Combo)</label>
                        <select id="addOnSel" class="clean-select">
                          <option value="NONE">Skip Snacks (₹0)</option>
                          <option value="POPCORN_COMBO">Caramel Popcorn + Cold Coffee (+₹240)</option>
                          <option value="NACHO_SUPREME">Masala Nachos + Soft Drink (+₹210)</option>
                          <option value="VIP_LOUNGE">VIP Lounge &amp; Priority Entry (+₹350)</option>
                          <option value="EVENT_HOODIE">Official Event Souvenir Tee (+₹499)</option>
                        </select>
                      </div>

                      <div class="field-group">
                        <label>Apply Offer / Promo Code</label>
                        <div style="display:flex;gap:6px;flex-wrap:wrap;margin-bottom:6px;">
                          <button class="chip" onclick="setPromo('CAMPUS20')">CAMPUS20 (20%)</button>
                          <button class="chip" onclick="setPromo('EARLY15')">EARLY15 (15%)</button>
                          <button class="chip" onclick="setPromo('JAVA10')">JAVA10 (10%)</button>
                          <button class="chip" onclick="setPromo('VIP25')">VIP25 (25%)</button>
                        </div>
                        <input id="promoInput" class="clean-input" placeholder="Enter promo code..." />
                      </div>

                      <div class="field-group">
                        <label>Payment Method</label>
                        <div style="display:grid;grid-template-columns:1fr 1fr;gap:8px;">
                          <select id="paySel" class="clean-select" onchange="syncPayPlaceholder()">
                            <option value="UPI">UPI (GPay / PhonePe)</option>
                            <option value="CARD">Credit / Debit Card</option>
                            <option value="WALLET">Campus Wallet</option>
                          </select>
                          <input id="payDetail" class="clean-input" value="mithun@okaxis" />
                        </div>
                      </div>

                      <div id="checkoutErr" class="notice-box warn-box hidden" style="margin-top:12px;"></div>
                      <button class="btn-crimson" style="width:100%;padding:13px;font-size:15px;margin-top:14px;" onclick="confirmAndPay()">Pay &amp; Get My Ticket</button>
                    </div>
                  </div>

                  <!-- DIGITAL E-TICKET MODAL -->
                  <div id="ticketModal" class="modal-backdrop hidden">
                    <div class="ticket-modal-card">
                      <div style="display:flex;justify-content:space-between;align-items:center;margin-bottom:14px;">
                        <span class="badge-green">✓ TICKET BOOKED! ENJOY THE SHOW</span>
                        <button class="close-x" onclick="closeTicketModal()">✕</button>
                      </div>
                      <div id="ticketRenderArea"></div>
                    </div>
                  </div>

                  <!-- CITY PICKER MODAL -->
                  <div id="cityModal" class="modal-backdrop hidden">
                    <div class="checkout-card" style="max-width:440px;">
                      <div style="display:flex;justify-content:space-between;align-items:center;margin-bottom:14px;">
                        <h3 style="margin:0;">Choose Your City</h3>
                        <button class="close-x" onclick="closeCityModal()">✕</button>
                      </div>
                      <div id="cityGrid" style="display:grid;grid-template-columns:1fr 1fr;gap:10px;"></div>
                    </div>
                  </div>

                  <script>
                """ + JS + """
                  </script>
                </body>
                </html>
                """;
    }

    private static final String CSS = """
            :root {
              --bg:#f5f4f0; --surface:#ffffff; --header:#1f2533; --border:#e2e8f0;
              --crimson:#e11d48; --crimson-dark:#be123c; --gold:#d97706; --green:#16a34a;
              --text:#1e293b; --muted:#64748b;
            }
            * { box-sizing:border-box; }
            body { margin:0; background:var(--bg); color:var(--text); font-family:'Segoe UI',system-ui,-apple-system,sans-serif; min-height:100vh; }
            .hidden { display:none !important; }
            .muted { color:var(--muted); font-size:13px; }
            .topbar {
              position:sticky; top:0; z-index:40; background:var(--header); color:#fff;
              padding:12px 28px; display:flex; align-items:center; justify-content:space-between; gap:16px; flex-wrap:wrap;
              box-shadow:0 4px 20px rgba(0,0,0,0.18);
            }
            .brand-wrap { display:flex; align-items:center; gap:12px; }
            .logo-mark {
              width:42px; height:42px; border-radius:12px; display:grid; place-items:center; font-size:22px;
              background:linear-gradient(135deg, #f84464, #d97706);
            }
            .logo-text { font-weight:900; font-size:21px; letter-spacing:0.3px; }
            .logo-text span { color:#fb7185; }
            .logo-sub { font-size:10px; letter-spacing:1.1px; color:#cbd5e1; font-weight:700; }
            .search-cluster { display:flex; align-items:center; gap:10px; flex:1; max-width:520px; }
            .city-pill {
              background:#2d3548; color:#fff; border:1px solid #475569; border-radius:8px;
              padding:9px 14px; font-weight:700; cursor:pointer; white-space:nowrap; font-size:13px;
            }
            .search-input {
              background:#fff; color:#1e293b; border:none; border-radius:8px; padding:10px 14px; font-size:13.5px; width:100%; outline:none;
            }
            .clean-input, .clean-select {
              background:#fff; color:#1e293b; border:1px solid #cbd5e1; border-radius:8px; padding:9px 12px; font-size:13.5px; width:100%; outline:none;
            }
            .nav-pills { display:flex; gap:8px; flex-wrap:wrap; }
            .nav-btn {
              background:transparent; color:#cbd5e1; border:1px solid transparent; padding:8px 14px;
              border-radius:8px; font-weight:700; font-size:13px; cursor:pointer;
            }
            .nav-btn.active, .nav-btn:hover { background:#2d3548; color:#fff; }
            .nav-btn.active { background:var(--crimson); color:#fff; }
            .org-btn { border:1px dashed #64748b; }
            .shell { max-width:1280px; margin:24px auto 60px; padding:0 22px; }
            .hero {
              border-radius:20px; padding:28px 32px; margin-bottom:24px;
              background:linear-gradient(120deg, #2b192e, #581c3a 55%, #9a3412);
              color:#fff; display:grid; grid-template-columns:1.35fr 1fr; gap:24px; align-items:center;
              box-shadow:0 16px 38px rgba(88,28,58,0.22);
            }
            @media(max-width:850px){ .hero { grid-template-columns:1fr; } }
            .hero img { width:100%; border-radius:14px; box-shadow:0 12px 30px rgba(0,0,0,0.35); border:2px solid rgba(255,255,255,0.2); }
            .hero h1 { margin:10px 0 8px; font-size:30px; line-height:1.18; }
            .badge-crimson { display:inline-block; background:#ffe4e6; color:#be123c; padding:4px 10px; border-radius:999px; font-size:11px; font-weight:800; letter-spacing:0.6px; text-transform:uppercase; }
            .badge-green { display:inline-block; background:#dcfce7; color:#166534; padding:4px 10px; border-radius:999px; font-size:11px; font-weight:800; }
            .filter-bar { display:flex; justify-content:space-between; align-items:center; flex-wrap:wrap; gap:12px; margin-bottom:20px; }
            .cat-pills { display:flex; gap:8px; flex-wrap:wrap; }
            .cat-pill, .chip {
              background:#fff; color:#334155; border:1px solid #cbd5e1;
              border-radius:999px; padding:8px 14px; font-size:12.5px; font-weight:700; cursor:pointer;
            }
            .cat-pill.active, .cat-pill:hover, .chip:hover { background:var(--crimson); color:#fff; border-color:var(--crimson); }
            .user-switch { display:flex; align-items:center; gap:8px; }
            .poster-grid { display:grid; grid-template-columns:repeat(auto-fill, minmax(290px, 1fr)); gap:20px; }
            .poster-card {
              background:#fff; border:1px solid var(--border); border-radius:16px; overflow:hidden;
              display:flex; flex-direction:column; transition:transform .2s ease, box-shadow .2s ease; cursor:pointer;
              box-shadow:0 4px 14px rgba(15,23,42,0.06);
            }
            .poster-card:hover { transform:translateY(-5px); box-shadow:0 16px 32px rgba(15,23,42,0.12); }
            .poster-img { width:100%; height:172px; object-fit:cover; display:block; }
            .poster-body { padding:16px; display:flex; flex-direction:column; gap:6px; flex:1; }
            .poster-body h3 { margin:2px 0 0; font-size:17px; color:#0f172a; }
            .poster-foot { margin-top:auto; padding-top:12px; display:flex; justify-content:space-between; align-items:center; border-top:1px solid #f1f5f9; }
            .btn-crimson { background:var(--crimson); color:#fff; border:none; border-radius:10px; padding:10px 18px; font-weight:800; cursor:pointer; font-size:13.5px; }
            .btn-crimson:hover { background:var(--crimson-dark); }
            .btn-gold { background:#f59e0b; color:#451a03; border:none; border-radius:10px; padding:10px 16px; font-weight:800; cursor:pointer; font-size:13px; }
            .btn-gold-sm { background:#fef3c7; color:#92400e; border:1px solid #fcd34d; border-radius:999px; padding:6px 12px; font-weight:700; cursor:pointer; font-size:12px; }
            .btn-dark { background:#1f2533; color:#fff; border:none; border-radius:10px; padding:10px 16px; font-weight:800; cursor:pointer; font-size:13px; }
            .white-card { background:#fff; border:1px solid var(--border); border-radius:16px; padding:20px; box-shadow:0 4px 14px rgba(15,23,42,0.05); }
            .modal-backdrop {
              position:fixed; inset:0; z-index:90; background:rgba(15,23,42,0.68); backdrop-filter:blur(4px);
              display:flex; justify-content:center; align-items:center; padding:16px; overflow-y:auto;
            }
            .guide-card {
              background:#fff; border-radius:20px; width:100%; max-width:840px; padding:24px;
              max-height:92vh; overflow-y:auto; box-shadow:0 28px 70px rgba(0,0,0,0.35);
            }
            .guide-top { display:grid; grid-template-columns:280px 1fr; gap:20px; align-items:start; }
            @media(max-width:720px){ .guide-top { grid-template-columns:1fr; } }
            .guide-top img { width:100%; border-radius:14px; border:1px solid var(--border); }
            .guide-pills { display:flex; gap:8px; flex-wrap:wrap; }
            .info-pill { background:#f1f5f9; color:#1e293b; padding:6px 12px; border-radius:8px; font-size:12.5px; font-weight:700; }
            .guide-sections { display:grid; grid-template-columns:1fr 1fr; gap:14px; margin-top:18px; }
            @media(max-width:720px){ .guide-sections { grid-template-columns:1fr; } }
            .guide-box { background:#f8fafc; border:1px solid #e2e8f0; border-radius:12px; padding:14px; }
            .guide-box h4 { margin:0 0 6px; font-size:13.5px; color:#0f172a; }
            .warn-box { background:#fef2f2 !important; border-color:#fecaca !important; }
            .guide-footer { margin-top:18px; padding-top:14px; border-top:1px solid #e2e8f0; display:flex; justify-content:space-between; align-items:center; flex-wrap:wrap; gap:12px; }
            .seat-studio {
              background:#fff; border-radius:20px; width:100%; max-width:900px;
              padding:20px 24px 0; position:relative; max-height:92vh; overflow-y:auto; box-shadow:0 28px 70px rgba(0,0,0,0.35);
            }
            .studio-head { display:flex; justify-content:space-between; align-items:flex-start; gap:12px; }
            .close-x { background:#f1f5f9; color:#334155; border:1px solid #cbd5e1; width:34px; height:34px; border-radius:8px; cursor:pointer; font-weight:800; }
            .showtimes { display:flex; gap:8px; flex-wrap:wrap; }
            .time-pill { background:#fff; border:1.5px solid #16a34a; color:#15803d; padding:6px 12px; border-radius:8px; font-size:12px; font-weight:700; cursor:pointer; }
            .time-pill.active { background:#16a34a; color:#fff; }
            .smart-bar { display:flex; justify-content:space-between; align-items:center; flex-wrap:wrap; gap:10px; margin:14px 0; padding:10px 14px; background:#f8fafc; border-radius:12px; border:1px solid #e2e8f0; }
            .smart-left, .smart-right { display:flex; gap:6px; align-items:center; flex-wrap:wrap; }
            .ttl-pill { font-size:12px; font-weight:700; color:#0369a1; padding:5px 10px; background:#e0f2fe; border-radius:999px; }
            .screen-wrap { text-align:center; margin:10px 0 18px; }
            .cinema-screen {
              width:72%; height:14px; margin:0 auto; border-radius:50%/100% 100% 0 0;
              background:linear-gradient(90deg, #cbd5e1, #60a5fa, #cbd5e1);
              box-shadow:0 8px 18px rgba(59,130,246,0.28);
            }
            .screen-caption { font-size:11px; letter-spacing:1.4px; color:#64748b; margin-top:7px; font-weight:800; }
            .auditorium { display:flex; flex-direction:column; gap:8px; align-items:center; padding:8px 0 18px; min-height:220px; }
            .zone-hdr { font-size:11.5px; font-weight:800; color:#475569; letter-spacing:0.6px; margin-top:8px; padding:3px 12px; background:#f1f5f9; border-radius:999px; }
            .seat-row { display:flex; align-items:center; gap:7px; }
            .row-lbl { width:20px; font-weight:800; font-size:12px; color:#64748b; text-align:center; }
            .aisle-gap { width:22px; }
            .bms-seat {
              width:38px; height:34px; border-radius:8px; display:flex; flex-direction:column;
              align-items:center; justify-content:center; font-size:11px; font-weight:800; cursor:pointer;
              transition:transform .12s ease, background .12s ease;
              user-select:none;
            }
            .bms-seat.AVAILABLE { background:#fff; color:#15803d; border:2px solid #16a34a; }
            .bms-seat.AVAILABLE:hover { background:#dcfce7; transform:scale(1.08); }
            .bms-seat.LOCKED { background:#fef3c7; color:#b45309; border:2px solid #f59e0b; }
            .bms-seat.BOOKED { background:#e2e8f0; color:#94a3b8; border:2px solid #cbd5e1; cursor:not-allowed; }
            .bms-seat.selected { background:#16a34a !important; color:#fff !important; border:2px solid #14532d !important; transform:scale(1.08); }
            .seat-legend { display:flex; gap:16px; justify-content:center; flex-wrap:wrap; font-size:12.5px; color:#475569; padding:8px 0 16px; font-weight:600; }
            .leg-box { display:inline-block; width:14px; height:14px; border-radius:4px; vertical-align:middle; margin-right:6px; }
            .leg-avail { background:#fff; border:2px solid #16a34a; }
            .leg-sel { background:#16a34a; border:2px solid #14532d; }
            .leg-hold { background:#fef3c7; border:2px solid #f59e0b; }
            .leg-sold { background:#e2e8f0; border:2px solid #cbd5e1; }
            .sticky-checkout {
              position:sticky; bottom:0; background:#fff; border-top:1px solid #e2e8f0; margin:0 -24px; padding:14px 24px;
              display:flex; justify-content:space-between; align-items:center; flex-wrap:wrap; gap:12px;
            }
            .checkout-card {
              background:#fff; border-radius:20px; width:100%; max-width:500px; padding:24px; box-shadow:0 28px 70px rgba(0,0,0,0.35);
            }
            .field-group { margin-top:14px; }
            .field-group label { display:block; font-size:12px; color:#475569; margin-bottom:5px; font-weight:700; }
            .notice-box { padding:10px 14px; border-radius:10px; background:#f0f9ff; border:1px solid #bae6fd; font-size:13px; color:#0f172a; }
            .ticket-modal-card { background:#fff; border-radius:20px; width:100%; max-width:680px; padding:22px; box-shadow:0 28px 70px rgba(0,0,0,0.35); }
            .eticket { display:flex; background:#1f2533; color:#fff; border-radius:16px; overflow:hidden; }
            .eticket-left { flex:1; padding:22px; border-right:2px dashed #475569; }
            .eticket-stub { width:195px; background:#111827; padding:20px; display:flex; flex-direction:column; align-items:center; justify-content:center; text-align:center; }
            .passes-grid { display:grid; grid-template-columns:repeat(auto-fill, minmax(340px, 1fr)); gap:16px; }
            .war-kpis { display:grid; grid-template-columns:repeat(auto-fit, minmax(200px, 1fr)); gap:14px; margin-bottom:18px; }
            .kpi-card { background:#fff; border:1px solid var(--border); border-radius:14px; padding:16px 20px; display:flex; flex-direction:column; gap:6px; }
            .kpi-card span { font-size:11px; color:var(--muted); font-weight:800; letter-spacing:0.8px; }
            .kpi-card strong { font-size:24px; color:var(--green); }
            .war-grid { display:grid; grid-template-columns:1fr 1fr; gap:18px; }
            @media(max-width:900px){ .war-grid { grid-template-columns:1fr; } }
            .oop-console {
              background:#0f172a; border-radius:10px; padding:12px; height:290px;
              overflow-y:auto; font-family:'Consolas',monospace; font-size:12px; color:#86efac; line-height:1.5;
            }
            .form-grid { display:grid; gap:10px; }
            .bar-row { margin-bottom:12px; }
            .bar-track { height:10px; background:#e2e8f0; border-radius:999px; overflow:hidden; margin-top:5px; }
            .bar-fill { height:100%; border-radius:999px; background:linear-gradient(90deg, #f84464, #d97706); }
            """;

    private static final String JS = """
            let allData = { events:[], cities:[], participants:[] };
            let activeCity = 'All Cities';
            let activeCat = 'ALL';
            let pendingEvent = null;
            let currentEvent = null;
            let selectedShowtime = '06:30 PM';
            let selectedSeats = new Set();
            let cachedSeats = [];
            let idemKey = 'WEB-' + Date.now();

            function switchTab(tab) {
              ['discover','passes','warroom'].forEach(t => {
                document.getElementById('view-' + t).classList.toggle('hidden', t !== tab);
                document.getElementById('nav-' + t).classList.toggle('active', t === tab);
              });
              if (tab === 'passes') loadPasses();
              if (tab === 'warroom') loadWarRoom();
            }

            function setCategoryFilter(cat, btn) {
              activeCat = cat;
              document.querySelectorAll('.cat-pill').forEach(b => b.classList.remove('active'));
              btn.classList.add('active');
              renderEvents();
            }

            async function loadEvents() {
              const q = document.getElementById('searchBox').value || '';
              const res = await fetch('/api/events?city=' + encodeURIComponent(activeCity) + '&q=' + encodeURIComponent(q));
              allData = await res.json();

              const ps = document.getElementById('participantSel');
              const prevP = ps.value;
              ps.innerHTML = '';
              allData.participants.forEach(p => ps.add(new Option(p.name + ' (' + p.type + ')', p.id)));
              if (prevP) ps.value = prevP;

              renderHero();
              renderEvents();
            }

            function renderHero() {
              const feat = allData.events[0];
              const hero = document.getElementById('heroBanner');
              if (!feat) { hero.innerHTML = ''; return; }
              hero.innerHTML = `
                <div>
                  <span class="badge-crimson">🔥 POPULAR IN ${feat.city.toUpperCase()} • ${feat.type}</span>
                  <h1>${feat.title}</h1>
                  <p style="font-size:15px;margin:0 0 10px;color:#fde68a;">📍 ${feat.venue} • 🕒 ${feat.date}</p>
                  <p style="margin:0 0 18px;color:#f1f5f9;">${feat.summary}</p>
                  <div style="display:flex;gap:12px;align-items:center;flex-wrap:wrap;">
                    <button class="btn-crimson" onclick="openGuidelinesModal('${feat.id}')">Book Tickets from ₹${feat.basePrice}</button>
                    <span style="color:#fde68a;font-size:13px;font-weight:700;">${feat.capacity - feat.booked} / ${feat.capacity} seats left</span>
                  </div>
                </div>
                <img src="${feat.poster}" alt="${feat.title}" />
              `;
            }

            function renderEvents() {
              const grid = document.getElementById('eventsGrid');
              grid.innerHTML = '';
              const list = allData.events.filter(ev => activeCat === 'ALL' || ev.type === activeCat);
              if (!list.length) {
                grid.innerHTML = '<div class="white-card muted">No shows match this filter in ' + activeCity + '.</div>';
                return;
              }
              list.forEach(ev => {
                const card = document.createElement('div');
                card.className = 'poster-card';
                card.onclick = () => openGuidelinesModal(ev.id);
                card.innerHTML = `
                  <img class="poster-img" src="${ev.poster}" alt="${ev.title}" />
                  <div class="poster-body">
                    <div style="display:flex;justify-content:space-between;align-items:center;">
                      <span class="badge-crimson">${ev.type}</span>
                      <span class="muted" style="font-weight:700;">📍 ${ev.city}</span>
                    </div>
                    <h3>${ev.title}</h3>
                    <div class="muted">${ev.venue}</div>
                    <div class="muted">🕒 ${ev.date} • ${ev.ageRestriction}</div>
                    <div class="poster-foot">
                      <div><strong>₹${ev.basePrice}</strong> <span class="muted">onwards</span></div>
                      <span class="badge-green">${ev.capacity - ev.booked}/${ev.capacity} seats</span>
                    </div>
                  </div>
                `;
                grid.appendChild(card);
              });
            }

            function openGuidelinesModal(eventId) {
              pendingEvent = allData.events.find(e => e.id === eventId);
              if (!pendingEvent) return;
              document.getElementById('guidePoster').src = pendingEvent.poster;
              document.getElementById('guideBadge').textContent = pendingEvent.type + ' • ' + pendingEvent.city;
              document.getElementById('guideTitle').textContent = pendingEvent.title;
              document.getElementById('guideVenue').textContent = '📍 ' + pendingEvent.venue + ' • ' + pendingEvent.date;
              document.getElementById('guideSummary').textContent = pendingEvent.summary;
              document.getElementById('guideAge').textContent = '🔞 Age: ' + pendingEvent.ageRestriction;
              document.getElementById('guideDress').textContent = '👔 Dress: ' + pendingEvent.dressCode;
              document.getElementById('guideTimings').textContent = pendingEvent.timingsNote;
              document.getElementById('guideCarry').textContent = pendingEvent.carryItems;
              document.getElementById('guideProhibited').textContent = pendingEvent.prohibitedItems;
              document.getElementById('guideSeatingRule').textContent = pendingEvent.frontRowPremium
                ? 'Live Stage Layout: Front rows nearest the stage are Platinum VIP; middle rows are Gold/Silver; back rows are Economy.'
                : 'Cinema & Theatre Layout: Front rows closest to the screen/stage are Economy; elevated back/balcony rows are Platinum for the best full view.';

              const times = ['11:30 AM', '03:15 PM', '06:30 PM', '09:45 PM'];
              selectedShowtime = '06:30 PM';
              const stRow = document.getElementById('guideShowtimes');
              stRow.innerHTML = '';
              times.forEach(t => {
                const sp = document.createElement('button');
                sp.className = 'time-pill' + (t === selectedShowtime ? ' active' : '');
                sp.textContent = t;
                sp.onclick = () => {
                  selectedShowtime = t;
                  stRow.querySelectorAll('.time-pill').forEach(x => x.classList.remove('active'));
                  sp.classList.add('active');
                };
                stRow.appendChild(sp);
              });

              document.getElementById('agreeGuidelines').checked = true;
              document.getElementById('guidelinesModal').classList.remove('hidden');
            }

            function closeGuidelinesModal() {
              document.getElementById('guidelinesModal').classList.add('hidden');
            }

            async function proceedToSeats() {
              if (!document.getElementById('agreeGuidelines').checked) {
                alert('Please confirm that you have read the age & safety guidelines.');
                return;
              }
              const ev = pendingEvent;
              closeGuidelinesModal();
              if (ev) await openSeatModal(ev.id);
            }

            async function openSeatModal(eventId) {
              currentEvent = allData.events.find(e => e.id === eventId);
              if (!currentEvent) return;
              selectedSeats.clear();
              idemKey = 'WEB-' + Date.now();
              document.getElementById('modalShowBadge').textContent = currentEvent.type + ' • ' + currentEvent.city;
              document.getElementById('modalShowTitle').textContent = currentEvent.title;
              document.getElementById('modalShowMeta').textContent = '📍 ' + currentEvent.venue + ' • 🕒 ' + selectedShowtime;
              document.getElementById('modalWaitCount').textContent = currentEvent.waitlist;
              document.getElementById('screenCaption').textContent = currentEvent.frontRowPremium
                ? 'LIVE STAGE THIS WAY ↑  (FRONT ROWS = PLATINUM VIP)'
                : 'SCREEN / STAGE THIS WAY ↑  (BACK BALCONY = PLATINUM RECLINER)';
              document.getElementById('seatModal').classList.remove('hidden');
              await refreshSeatOverlay();
            }

            function closeSeatModal() {
              document.getElementById('seatModal').classList.add('hidden');
              currentEvent = null;
            }

            async function refreshSeatOverlay() {
              if (!currentEvent) return;
              try {
                const res = await fetch('/api/seats?eventId=' + encodeURIComponent(currentEvent.id));
                if (!res.ok) return;
                const data = await res.json();
                cachedSeats = data.seats || [];
                renderSeatGrid(data);
              } catch (err) {
                console.error('Seat load error', err);
              }
            }

            function renderSeatGrid(data) {
              const gridEl = document.getElementById('auditoriumGrid');
              gridEl.innerHTML = '';
              const rows = data.rows, cols = data.cols;
              const half = Math.floor(cols / 2);
              let lastTier = '';
              let maxTtl = 0;

              for (let r = 0; r < rows; r++) {
                const rowSeats = data.seats.slice(r * cols, (r + 1) * cols);
                if (!rowSeats.length) continue;
                if (rowSeats[0].tier !== lastTier) {
                  lastTier = rowSeats[0].tier;
                  const hdr = document.createElement('div');
                  hdr.className = 'zone-hdr';
                  hdr.textContent = `${lastTier} — ₹${rowSeats[0].price}`;
                  gridEl.appendChild(hdr);
                }

                const rowEl = document.createElement('div');
                rowEl.className = 'seat-row';
                const lbl = document.createElement('div');
                lbl.className = 'row-lbl';
                lbl.textContent = String.fromCharCode(65 + r);
                rowEl.appendChild(lbl);

                rowSeats.forEach((s, idx) => {
                  if (idx === half) {
                    const gap = document.createElement('div');
                    gap.className = 'aisle-gap';
                    rowEl.appendChild(gap);
                  }
                  if (s.status === 'BOOKED' && selectedSeats.has(s.code)) {
                    selectedSeats.delete(s.code);
                  }
                  if (s.ttl > maxTtl) maxTtl = s.ttl;
                  const seatBtn = document.createElement('button');
                  seatBtn.type = 'button';
                  seatBtn.className = `bms-seat ${s.status}` + (selectedSeats.has(s.code) ? ' selected' : '');
                  seatBtn.title = `${s.code} • ${s.tier} • ₹${s.price} • ${s.status}`;
                  seatBtn.innerHTML = s.status === 'LOCKED'
                    ? `<span>${s.code}</span><small style="font-size:8px">${s.ttl}s</small>`
                    : s.code;
                  seatBtn.onclick = () => {
                    if (s.status === 'BOOKED') return;
                    if (selectedSeats.has(s.code)) selectedSeats.delete(s.code);
                    else selectedSeats.add(s.code);
                    seatBtn.classList.toggle('selected', selectedSeats.has(s.code));
                    updateStickyBar();
                  };
                  rowEl.appendChild(seatBtn);
                });
                gridEl.appendChild(rowEl);
              }

              document.getElementById('modalLockBadge').textContent = maxTtl > 0
                ? `🔒 Active Seat Hold: ${maxTtl}s left`
                : 'Tap any green seat to select';
              updateStickyBar();
            }

            function updateStickyBar() {
              const arr = Array.from(selectedSeats);
              if (!arr.length) {
                document.getElementById('stickySeats').textContent = 'No seats selected';
                document.getElementById('stickyPriceHint').textContent = 'Tap seats above or pick 1–4 seats';
                return;
              }
              let est = 0;
              arr.forEach(c => {
                const found = cachedSeats.find(s => s.code === c);
                if (found) est += found.price;
              });
              document.getElementById('stickySeats').textContent = `${arr.length} Seat(s): ${arr.join(', ')}`;
              document.getElementById('stickyPriceHint').textContent = `Subtotal ₹${est.toFixed(0)} (Student / VIP / Promo discounts apply next)`;
            }

            async function autoPickSeats(count) {
              if (!currentEvent) return;
              const res = await fetch(`/api/recommend?eventId=${encodeURIComponent(currentEvent.id)}&count=${count}`);
              const data = await res.json();
              selectedSeats = new Set(data.seats || []);
              refreshSeatOverlay();
            }

            async function postForm(url, obj) {
              const body = new URLSearchParams(obj).toString();
              const res = await fetch(url, { method:'POST', headers:{'Content-Type':'application/x-www-form-urlencoded'}, body });
              return res.json();
            }

            async function holdSelected() {
              const seats = Array.from(selectedSeats).join(',');
              if (!seats) return alert('Tap at least 1 green seat first.');
              const out = await postForm('/api/lock', {
                eventId: currentEvent.id,
                seats,
                participantId: document.getElementById('participantSel').value,
                ttl: '90'
              });
              if (!out.ok) alert(out.error);
              refreshSeatOverlay();
            }

            async function joinWaitlistModal() {
              const out = await postForm('/api/waitlist', {
                eventId: currentEvent.id,
                participantId: document.getElementById('participantSel').value
              });
              if (out.ok) {
                document.getElementById('modalWaitCount').textContent = out.position;
                alert('Added to Waitlist! You are at position #' + out.position);
              }
            }

            function openCheckoutDrawer() {
              if (!selectedSeats.size) return alert('Tap at least 1 seat first.');
              document.getElementById('checkoutErr').classList.add('hidden');
              const pTxt = document.getElementById('participantSel').selectedOptions[0].text;
              document.getElementById('checkoutSummary').innerHTML =
                `<strong>${currentEvent.title}</strong> (${selectedShowtime})<br><span class="muted">Seats: ${Array.from(selectedSeats).join(', ')} • ${pTxt}</span>`;
              document.getElementById('checkoutModal').classList.remove('hidden');
            }

            function closeCheckoutModal() { document.getElementById('checkoutModal').classList.add('hidden'); }
            function setPromo(code) { document.getElementById('promoInput').value = code; }
            function syncPayPlaceholder() {
              const v = document.getElementById('paySel').value;
              document.getElementById('payDetail').value = v === 'CARD' ? '4242' : (v === 'WALLET' ? 'CampusAccount' : 'mithun@okaxis');
            }

            async function confirmAndPay() {
              const out = await postForm('/api/book', {
                eventId: currentEvent.id,
                seats: Array.from(selectedSeats).join(','),
                participantId: document.getElementById('participantSel').value,
                category: document.getElementById('catSel').value,
                addOn: document.getElementById('addOnSel').value,
                paymentType: document.getElementById('paySel').value,
                paymentDetail: document.getElementById('payDetail').value,
                promo: document.getElementById('promoInput').value,
                idempotencyKey: idemKey
              });
              if (!out.ok) {
                const err = document.getElementById('checkoutErr');
                err.textContent = out.error;
                err.classList.remove('hidden');
                return;
              }
              closeCheckoutModal();
              closeSeatModal();
              selectedSeats.clear();
              idemKey = 'WEB-' + Date.now();
              showTicketSuccess(out.bookings);
              loadEvents();
            }

            function showTicketSuccess(bookings) {
              const b = bookings[0];
              const area = document.getElementById('ticketRenderArea');
              area.innerHTML = `
                <div class="eticket">
                  <div class="eticket-left">
                    <span class="badge-crimson">${b.eventType}</span>
                    <h2 style="margin:8px 0 4px;">${b.eventTitle}</h2>
                    <div style="color:#cbd5e1;font-size:13px;">📍 ${b.venue}</div>
                    <div style="display:grid;grid-template-columns:1fr 1fr;gap:12px;margin-top:16px;">
                      <div><div style="color:#94a3b8;font-size:11px;">ATTENDEE</div><strong>${b.attendee}</strong></div>
                      <div><div style="color:#94a3b8;font-size:11px;">SEAT(S)</div><strong>${bookings.map(x => x.seat).join(', ')}</strong></div>
                      <div><div style="color:#94a3b8;font-size:11px;">BOOKING ID</div><strong>${b.id}</strong></div>
                      <div><div style="color:#94a3b8;font-size:11px;">TOTAL PAID</div><strong>₹${bookings.reduce((s,x)=>s+x.amount,0).toFixed(2)}</strong></div>
                    </div>
                  </div>
                  <div class="eticket-stub">
                    ${b.qrSvg}
                    <div style="font-family:monospace;color:#38bdf8;margin-top:10px;font-weight:700;">${b.token}</div>
                    <div style="color:#94a3b8;font-size:11px;margin-top:4px;">Show at Venue Gate</div>
                    <a href="/api/ticket-html?bookingId=${encodeURIComponent(b.id)}" target="_blank" style="margin-top:8px;color:#fda4af;font-size:11.5px;font-weight:700;text-decoration:none;">🖨️ Printable E-Ticket ↗</a>
                  </div>
                </div>
              `;
              document.getElementById('ticketModal').classList.remove('hidden');
            }
            function closeTicketModal() { document.getElementById('ticketModal').classList.add('hidden'); }

            async function loadPasses() {
              const res = await fetch('/api/bookings');
              const rows = await res.json();
              const grid = document.getElementById('passesGrid');
              grid.innerHTML = '';
              rows.slice().reverse().forEach(b => {
                const div = document.createElement('div');
                div.className = 'white-card';
                div.innerHTML = `
                  <div style="display:flex;justify-content:space-between;align-items:center;">
                    <code>${b.bookingId}</code>
                    <span class="${b.status==='CANCELLED'?'badge-crimson':'badge-green'}">${b.status}</span>
                  </div>
                  <h3 style="margin:8px 0 4px;">${b.event}</h3>
                  <div class="muted">${b.attendee} • Seat <strong>${b.seat}</strong> • ₹${b.amount.toFixed(2)}</div>
                  <div style="display:flex;justify-content:space-between;align-items:center;margin-top:14px;gap:8px;flex-wrap:wrap;">
                    <code style="color:#0284c7;font-weight:700;">${b.token}</code>
                    <div style="display:flex;gap:6px;">
                      <a class="chip" style="text-decoration:none;" href="/api/ticket-html?bookingId=${encodeURIComponent(b.bookingId)}" target="_blank">🖨️ Print Pass</a>
                      ${b.status==='CONFIRMED' ? `<button class="chip" onclick="cancelBooking('${b.bookingId}')">Cancel Ticket</button>` : ''}
                    </div>
                  </div>
                `;
                grid.appendChild(div);
              });
            }

            async function cancelBooking(id) {
              const out = await postForm('/api/cancel', { bookingId: id });
              if (!out.ok) alert(out.error);
              loadPasses();
              loadEvents();
            }

            async function verifyGate() {
              const token = document.getElementById('gateToken').value;
              const res = await fetch('/verify?token=' + encodeURIComponent(token));
              const txt = await res.text();
              const box = document.getElementById('gateBanner');
              box.className = 'notice-box';
              box.style.marginBottom = '16px';
              box.innerHTML = txt.includes('PASS VERIFIED')
                ? '<strong style="color:#16a34a;">✓ TICKET VERIFIED &amp; CHECKED IN!</strong>'
                : '<strong style="color:#dc2626;">✕ INVALID OR UNKNOWN GATE TOKEN</strong>';
              loadPasses();
            }

            async function loadWarRoom() {
              const [evRes, traceRes] = await Promise.all([
                fetch('/api/events?city=All%20Cities'),
                fetch('/api/trace')
              ]);
              const evData = await evRes.json();
              const traceData = await traceRes.json();

              document.getElementById('kpiRev').textContent = '₹' + evData.totalRevenue.toFixed(0);
              document.getElementById('kpiPasses').textContent = evData.activeBookings;
              document.getElementById('kpiShows').textContent = evData.events.length;
              document.getElementById('kpiWait').textContent = evData.events.reduce((s,e)=>s+e.waitlist,0);

              const charts = document.getElementById('chartsArea');
              charts.innerHTML = '';
              evData.events.forEach(e => {
                const pct = Math.round((e.booked / Math.max(1, e.capacity)) * 100);
                charts.innerHTML += `
                  <div class="bar-row">
                    <div style="display:flex;justify-content:space-between;font-size:12.5px;">
                      <span>${e.title}</span><span class="muted">${e.booked}/${e.capacity} (${pct}%)</span>
                    </div>
                    <div class="bar-track"><div class="bar-fill" style="width:${pct}%;"></div></div>
                  </div>`;
              });

              const box = document.getElementById('oopStream');
              box.innerHTML = traceData.entries.map(l => `<div>${l.replace(/</g,'&lt;')}</div>`).join('');
              box.scrollTop = box.scrollHeight;
            }

            async function runFlashSale() {
              const target = allData.events[0];
              if (!target) return;
              const out = await postForm('/api/flash-sale', { eventId: target.id });
              const resEl = document.getElementById('flashSaleResult');
              resEl.classList.remove('hidden');
              resEl.innerHTML = `⚡ <strong>${out.threads} Concurrent Buyers</strong> raced on '${target.title}' → <strong>${out.booked} Booked</strong>, <strong>${out.blocked} Double-Bookings Blocked</strong>!`;
              loadEvents();
              loadWarRoom();
            }

            async function createShow() {
              const out = await postForm('/api/events/create', {
                kind: document.getElementById('newEvKind').value,
                title: document.getElementById('newEvTitle').value,
                city: document.getElementById('newEvCity').value,
                venue: document.getElementById('newEvVenue').value,
                price: document.getElementById('newEvPrice').value,
                d1: document.getElementById('newEvD1').value,
                d2: document.getElementById('newEvD2').value
              });
              if (out.ok) { await loadEvents(); loadWarRoom(); alert('Published: ' + out.title); }
              else alert(out.error);
            }

            async function createParticipant() {
              const out = await postForm('/api/participants/create', {
                type: document.getElementById('newPType').value,
                name: document.getElementById('newPName').value,
                email: document.getElementById('newPEmail').value,
                extra: document.getElementById('newPExtra').value
              });
              if (out.ok) { await loadEvents(); loadWarRoom(); alert('Registered: ' + out.name); }
              else alert(out.error);
            }

            function openCityModal() {
              const grid = document.getElementById('cityGrid');
              grid.innerHTML = '';
              allData.cities.forEach(c => {
                const btn = document.createElement('button');
                btn.className = 'chip';
                btn.textContent = '📍 ' + c;
                btn.onclick = () => {
                  activeCity = c;
                  document.getElementById('activeCityLabel').textContent = c;
                  closeCityModal();
                  loadEvents();
                };
                grid.appendChild(btn);
              });
              document.getElementById('cityModal').classList.remove('hidden');
            }
            function closeCityModal() { document.getElementById('cityModal').classList.add('hidden'); }

            loadEvents();
            setInterval(() => {
              if (!document.getElementById('seatModal').classList.contains('hidden')) refreshSeatOverlay();
              if (!document.getElementById('view-warroom').classList.contains('hidden')) loadWarRoom();
            }, 2500);
            """;
}
