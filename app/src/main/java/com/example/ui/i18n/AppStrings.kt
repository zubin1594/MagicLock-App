package com.example.ui.i18n

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf

/**
 * Interface-backed localization contract (zero constructor arguments).
 * Avoids the JVM/ART 255-parameter method signature limit (ClassFormatError)
 * that occurs when a data class holds 255+ string fields.
 */
@Immutable
interface AppStrings {
    val langCode: String
    // Common
    val appName: String
    val cancel: String
    val continueLabel: String
    val back: String
    val retry: String
    val refresh: String
    val close: String
    val save: String
    val apply: String
    val signOut: String
    val downloadPdf: String
    val sharePdf: String
    val emailPdf: String
    val weekly: String
    val monthly: String
    val all: String
    val pending: String
    val paid: String
    val regular: String
    val renewed: String
    val copied: String
    val call: String
    val whatsapp: String
    val searchPlaceholder: String
    val loading: String
    val requiredFieldHint: String
    val emailSending: String
    val cash: String
    val upi: String
    // Navigation
    val navHome: String
    val navDealers: String
    val navReports: String
    val navProfile: String
    val navLeads: String
    val navMyB2bLeads: String
    val navFollowUps: String
    val askSurakshaTitle: String
    val askSurakshaSubtitle: String
    val quickActionsTitle: String
    val quickActionsSubtitle: String
    val quickActionNewOrder: String
    val quickActionNewOrderSub: String
    val quickActionRenewInsurance: String
    val quickActionRenewInsuranceSub: String
    val quickActionAddDealer: String
    val quickActionAddDealerSub: String
    // Mandatory Location Gate
    val locationRequiredTitle: String
    val locationRequiredBody: String
    val allowPreciseLocation: String
    val openAppSettings: String
    // Login, Forgot Password, AppLock & Guest Warning
    val loginPortalSubtitle: String
    val signInTitle: String
    val signInSubtitle: String
    val emailLabel: String
    val passwordLabel: String
    val forgotPassword: String
    val signInButton: String
    val quickUnlockLabel: String
    val loginWithBiometrics: String
    val loginWithPasscode: String
    val continueAsGuest: String
    val guestWarningTitle: String
    val guestWarningBody: String
    val guestWarningDealerBold: String
    val lightMode: String
    val darkMode: String
    val forgotPasswordTitle: String
    val forgotPasswordStep1Subtitle: String
    val forgotPasswordStep2Subtitle: String
    val sendOtpButton: String
    val otpLabel: String
    val newPasswordLabel: String
    val confirmPasswordLabel: String
    val resetPasswordButton: String
    val enterPasscodeTitle: String
    val enterPasscodeSubtitle: String
    val incorrectPasscodeError: String
    val welcomeBackPrefix: String
    val appLockSubtitle: String
    val usePasswordInstead: String
    val biometricPromptTitle: String
    val biometricPromptSubtitle: String
    val usePasscodeInstead: String
    // Dashboard & Charts
    val partnerDesk: String
    val dealerNetworkFilter: String
    val allNetwork: String
    val myDirect: String
    val salesOverview: String
    val networkSalesPulse: String
    val recentCustomerOrders: String
    val noOrdersTitle: String
    val noOrdersSubtitle: String
    val refreshOrders: String
    val kpiTotalSales: String
    val kpiTotalOrders: String
    val kpiTopProduct: String
    val kpiPendingPayments: String
    val kpiInsuranceRenewed: String
    val kpiMonthlyTarget: String
    val renewInsurance: String
    val orderNoLabel: String
    val customerSearchPlaceholder: String
    val unitsSoldLabel: String
    val totalRevenueLabel: String
    val tapToExpandReceipt: String
    val tapToCollapseReceipt: String
    val customerLabel: String
    val phoneLabel: String
    val addressLabel: String
    val policyNumberLabel: String
    val paymentModeLabel: String
    val totalLabel: String
    val qtyLabel: String
    val itemLabel: String
    val amountLabel: String
    val officialReceiptBanner: String
    val thankYouReceiptFooter: String
    // Telecaller My B2B Leads & CRM
    val myAssignedLeadsTitle: String
    val myAssignedLeadsSubtitle: String
    val assignedLeadsKpi: String
    val followUpKpi: String
    val closedWonKpi: String
    val pipelineValueKpi: String
    val searchB2bLeadsPlaceholder: String
    val statusNew: String
    val statusContacted: String
    val statusFollowUp: String
    val statusClosedWon: String
    val statusLost: String
    val routingStateAuto: String
    val routingPersonalLink: String
    val routingUniversalPool: String
    val budgetSlabLabel: String
    val dealAmountLabel: String
    val updateStatusAction: String
    val updateLeadSheetTitle: String
    val selectLeadStatusLabel: String
    val dealAmountInputLabel: String
    val notesInputLabel: String
    val notesPlaceholder: String
    val saveLeadUpdate: String
    val noB2bLeadsTitle: String
    val noB2bLeadsSubtitle: String
    val openAssignedLeadsBanner: String
    // Telecaller Meta Ads CRM
    val crmLeadsTitle: String
    val crmFollowUpsTitle: String
    val crmSubtitle: String
    val totalLeadsKpi: String
    val attendedKpi: String
    val unattendedKpi: String
    val convertedKpi: String
    val conversionFunnelTitle: String
    val nextFollowUpLabel: String
    val updateFollowUpButton: String
    val noCrmLeadsTitle: String
    val noCrmLeadsSubtitle: String
    // Distributor Dealers Tab & Add Dealer Form
    val dealersTabTitle: String
    val dealersTabSubtitle: String
    val addDealerButton: String
    val searchDealersPlaceholder: String
    val totalDealersKpi: String
    val activeGpsKpi: String
    val networkOrdersKpi: String
    val noDealersTitle: String
    val noDealersSubtitle: String
    val dealerDetailTitle: String
    val liveLocationPreviewTitle: String
    val tapMapToOpenDirections: String
    val liveGpsBadge: String
    val territoryAreaBadge: String
    val dealerPunchedOrdersTitle: String
    val dealerNoOrdersYet: String
    val addDealerSheetTitle: String
    val addDealerSheetSubtitle: String
    val fullNameLabel: String
    val aadhaarLabel: String
    val aadhaarHint: String
    val phone10Label: String
    val pincodeLabel: String
    val districtLabel: String
    val stateLockedLabel: String
    val stateLockedHint: String
    val createDealerSubmit: String
    val dealerCreatedEmailNote: String
    // Reports
    val reportsTitle: String
    val salesReportTab: String
    val insuranceReportTab: String
    val allRecordsTab: String
    val pendingTab: String
    val fromDate: String
    val toDate: String
    val clearDateFilter: String
    val downloadReports: String
    val dateRangeFilter: String
    val stateLockedPrefix: String
    val noMatchingRecords: String
    val exportCsvButton: String
    val exportPdfButton: String
    val matchingRecordsSuffix: String
    // New Order & Renew Policy
    val newCustomerOrder: String
    val orderConfirmed: String
    val orderPunched: String
    val addMultipleProducts: String
    val multiProductsHint: String
    val continueNextStep: String
    val continueToPayment: String
    val reviewSummary: String
    val confirmAndPunchOrder: String
    val backToDashboard: String
    val orderSummaryTitle: String
    val receiptSummary: String
    val resendEmailPdf: String
    val emailPdfDispatched: String
    val selectPaymentMode: String
    val paymentStatus: String
    val orderQuantity: String
    val productsSelectedSuffix: String
    val renewPolicyTitle: String
    val policyRenewedTitle: String
    val validUntilPrefix: String
    val renewalPdfEmailedTo: String
    val noOrdersToRenew: String
    val selectOrderLabel: String
    val customerEmailForPdfLabel: String
    val validEmailError: String
    val requiredRenewalEmailHint: String
    val renewalAmountLabel: String
    val upiTxnIdLabel: String
    val receiptRefOptionalLabel: String
    val confirmRenewalButton: String
    // Profile, Edit Profile, Crop Editor & Digital ID Card
    val profileTitle: String
    val digitalIdTitle: String
    val idAuthorizedPartner: String
    val idBloodGroupLabel: String
    val idLocationLabel: String
    val idPhoneLabel: String
    val idPartnerIdLabel: String
    val idScanToVerify: String
    val downloadId: String
    val shareId: String
    val idSavedSuccess: String
    val idSaveFailed: String
    val appearanceSection: String
    val languageSection: String
    val languageSubtitle: String
    val securitySection: String
    val biometricUnlock: String
    val biometricSubtitle: String
    val passcodePin: String
    val passcodeSubtitle: String
    val lockAppNow: String
    val lockAppSubtitle: String
    val changePin: String
    val setupPinTitle: String
    val setupPinSubtitle: String
    val editProfile: String
    val editProfileSubtitle: String
    val changeProfilePhoto: String
    val cropRotateTitle: String
    val cropRotateSubtitle: String
    val rotateLeft: String
    val rotateRight: String
    val resetCrop: String
    val circleGuide: String
    val squareGuide: String
    val dobLabel: String
    val bloodGroupLabel: String
    val customizeDashboard: String
    val customizeDashboardSubtitle: String
    val downloadsTitle: String
    val downloadsSubtitle: String
    val changePassword: String
    val changePasswordSubtitle: String
    val currentPasswordLabel: String
    val updatePasswordButton: String
    val broadcastAlerts: String
    val officialChannelsTitle: String
    val officialChannelsSubtitle: String
    val whatsappSupport: String
    val signOutConfirmTitle: String
    val signOutConfirmBody: String
    val saveProfile: String
    val readOnlyAdminNote: String
    // Guest Portal
    val guestPortalTitle: String
    val guestPortalSubtitle: String
    val guestWarrantyTab: String
    val guestRenewTab: String
    val guestAskAiTab: String
    val backToLogin: String
    val registerWarrantyButton: String
    val warrantyRegisteredTitle: String
    val purchaseSourceLabel: String
    val productModelLabel: String
    val serialNumberLabel: String
    val invoiceDateLabel: String
    // Alerts, Downloads, Social Gate
    val alertsCenterTitle: String
    val noAlertsTitle: String
    val noAlertsSubtitle: String
    val markRead: String
    val readBadge: String
    val noDownloadsTitle: String
    val noDownloadsSubtitle: String
    val openDownload: String
    val socialGateTitle: String
    val socialGateSubtitle: String
    val followInstagram: String
    val subscribeYoutube: String
    val completedBadge: String
    // AI
    val aiQuickQuestions: String
    val aiListening: String
    val aiThinking: String
    val aiHighVolumeFallback: String
    val aiInputPlaceholder: String
    val aiSpeakPrompt: String

    val isHi: Boolean get() = langCode == "hi"
    val searchCustomerPlaceholder: String get() = customerSearchPlaceholder
    val statusPaid: String get() = paid
    val statusPending: String get() = pending
    val callAction: String get() = call
    val whatsappAction: String get() = whatsapp
    val policyPdf: String get() = if (isHi) "पॉलिसी PDF" else "Policy PDF"
    val leadStatusNew: String get() = statusNew
    val welcomeBack: String get() = welcomeBackPrefix
    val unlockWithBiometrics: String get() = loginWithBiometrics
    val useEmailPassword: String get() = usePasswordInstead
    val appTitle: String get() = appName
    val quickUnlockDivider: String get() = quickUnlockLabel
    val passcodeLock: String get() = passcodePin
    val unlockLabel: String get() = if (isHi) "अनलॉक करें" else "Unlock"
    val resetPasswordTitle: String get() = forgotPasswordTitle
    val forgotPasswordDesc: String get() = forgotPasswordStep1Subtitle
    val sendOtp: String get() = sendOtpButton
    val resendOtp: String get() = if (isHi) "OTP पुनः भेजें" else "Resend OTP"
    val downloadsCenterTitle: String get() = downloadsTitle
    val downloadsCenterSubtitle: String get() = downloadsSubtitle
    val categoryAll: String get() = all
    val categoryVideos: String get() = if (isHi) "वीडियो" else "Videos"
    val categoryBrochures: String get() = if (isHi) "ब्रोशर" else "Brochures"
    val categoryManuals: String get() = if (isHi) "मैनुअल" else "Manuals"
    val downloadAction: String get() = if (isHi) "डाउनलोड" else "Download"
    val openAction: String get() = if (isHi) "खोलें" else "Open"
    val allDates: String get() = if (isHi) "सभी तिथियाँ" else "All Dates"
    val filterRegular: String get() = regular
    val filterRenewed: String get() = renewed
    val filterPending: String get() = pending
    val renewLabel: String get() = if (isHi) "नवीनीकरण" else "Renew"
    val applyLabel: String get() = apply
    val downloadAllReports: String get() = downloadReports
    val doneLabel: String get() = completedBadge
    val followUpsTitle: String get() = crmFollowUpsTitle
    val metaAdsCrmTitle: String get() = crmLeadsTitle
    val roleTelecaller: String get() = if (isHi) "टेलीकॉलर" else "Telecaller"
    val yesLabel: String get() = if (isHi) "हाँ" else "Yes"
    val noLabel: String get() = if (isHi) "नहीं" else "No"
    val updateLeadStatusTitle: String get() = updateLeadSheetTitle
}

object EnglishAppStrings : AppStrings {
    override val langCode: String = "en"
    override val appName: String = "Magic Lock"
    override val cancel: String = "Cancel"
    override val continueLabel: String = "Continue"
    override val back: String = "Back"
    override val retry: String = "Retry"
    override val refresh: String = "Refresh"
    override val close: String = "Close"
    override val save: String = "Save"
    override val apply: String = "Apply"
    override val signOut: String = "Sign Out"
    override val downloadPdf: String = "Download PDF"
    override val sharePdf: String = "Share PDF"
    override val emailPdf: String = "Email PDF"
    override val weekly: String = "Weekly"
    override val monthly: String = "Monthly"
    override val all: String = "All"
    override val pending: String = "Pending"
    override val paid: String = "Paid"
    override val regular: String = "Regular"
    override val renewed: String = "Renewed"
    override val copied: String = "Copied"
    override val call: String = "Call"
    override val whatsapp: String = "WhatsApp"
    override val searchPlaceholder: String = "Search..."
    override val loading: String = "Loading..."
    override val requiredFieldHint: String = "Required field"
    override val emailSending: String = "Emailing PDF..."
    override val cash: String = "Cash"
    override val upi: String = "UPI"
    override val navHome: String = "Home"
    override val navDealers: String = "Dealers"
    override val navReports: String = "Reports"
    override val navProfile: String = "Profile"
    override val navLeads: String = "CRM"
    override val navMyB2bLeads: String = "My Leads"
    override val navFollowUps: String = "Follow-ups"
    override val askSurakshaTitle: String = "Ask Suraksha!!!"
    override val askSurakshaSubtitle: String = "Magic Lock Voice & Chat AI Assistant"
    override val quickActionsTitle: String = "Quick Actions"
    override val quickActionsSubtitle: String = "Start a live Magic Lock order, insurance renewal, or partner action"
    override val quickActionNewOrder: String = "New Order"
    override val quickActionNewOrderSub: String = "Full-screen product catalog, KYC verification, Email PDF & Cash/UPI billing"
    override val quickActionRenewInsurance: String = "Insurance Renewal"
    override val quickActionRenewInsuranceSub: String = "Fixed ₹149 Razorpay renewal · Instant policy verification & PDF"
    override val quickActionAddDealer: String = "Add Dealer"
    override val quickActionAddDealerSub: String = "Register a new sub-dealer under your state with auto welcome email"
    override val locationRequiredTitle: String = "Location Access Required"
    override val locationRequiredBody: String = "Magic Lock requires Precise Location (ACCESS_FINE_LOCATION) on login to sync field territory check-ins automatically in the background."
    override val allowPreciseLocation: String = "Allow Precise Location"
    override val openAppSettings: String = "Open App Settings"
    override val loginPortalSubtitle: String = "magiclockdc.com • Partner & Customer Portal"
    override val signInTitle: String = "Sign in to your account"
    override val signInSubtitle: String = "Enter your registered credentials to continue."
    override val emailLabel: String = "Email"
    override val passwordLabel: String = "Password"
    override val forgotPassword: String = "Forgot Password?"
    override val signInButton: String = "Sign In"
    override val quickUnlockLabel: String = "QUICK UNLOCK"
    override val loginWithBiometrics: String = "Login with Biometrics"
    override val loginWithPasscode: String = "Login with 4-Digit Passcode"
    override val continueAsGuest: String = "Continue as Guest Customer"
    override val guestWarningTitle: String = "Guest Customer Notice"
    override val guestWarningBody: String = "Note: Use this option only if you have purchased products from Amazon, Official Website, or any other source."
    override val guestWarningDealerBold: String = "FOR DEALERS / DISTRIBUTORS: Login via Email & Password Only."
    override val lightMode: String = "Minimal Light"
    override val darkMode: String = "Pitch Black (Dark)"
    override val forgotPasswordTitle: String = "Reset Password"
    override val forgotPasswordStep1Subtitle: String = "Enter your registered email to receive a 6-digit OTP."
    override val forgotPasswordStep2Subtitle: String = "Enter the 6-digit OTP and set your new password."
    override val sendOtpButton: String = "Send 6-Digit OTP"
    override val otpLabel: String = "6-Digit OTP"
    override val newPasswordLabel: String = "New Password"
    override val confirmPasswordLabel: String = "Confirm Password"
    override val resetPasswordButton: String = "Reset Password"
    override val enterPasscodeTitle: String = "Enter 4-Digit Passcode"
    override val enterPasscodeSubtitle: String = "Enter your Magic Lock PIN to unlock immediately."
    override val incorrectPasscodeError: String = "Incorrect passcode. Please try again."
    override val welcomeBackPrefix: String = "Welcome back,"
    override val appLockSubtitle: String = "Unlock your Magic Lock workspace with Biometrics or 4-Digit PIN."
    override val usePasswordInstead: String = "Sign in with Email & Password"
    override val biometricPromptTitle: String = "Unlock Magic Lock"
    override val biometricPromptSubtitle: String = "Verify with fingerprint or face recognition"
    override val usePasscodeInstead: String = "Use 4-Digit Passcode"
    override val partnerDesk: String = "Partner Desk"
    override val dealerNetworkFilter: String = "Dealer Network Filter"
    override val allNetwork: String = "All Network"
    override val myDirect: String = "My Direct"
    override val salesOverview: String = "Sales Overview"
    override val networkSalesPulse: String = "Network Sales Pulse"
    override val recentCustomerOrders: String = "Recent Customer Orders"
    override val noOrdersTitle: String = "No orders recorded yet"
    override val noOrdersSubtitle: String = "Live orders will appear here. Tap the floating + button to punch a new order."
    override val refreshOrders: String = "Refresh Orders"
    override val kpiTotalSales: String = "Total Sales"
    override val kpiTotalOrders: String = "Total Orders"
    override val kpiTopProduct: String = "Top Product"
    override val kpiPendingPayments: String = "Pending Payments"
    override val kpiInsuranceRenewed: String = "Insurance Renewed"
    override val kpiMonthlyTarget: String = "Monthly Target"
    override val renewInsurance: String = "Renew Insurance"
    override val orderNoLabel: String = "ORDER NO."
    override val customerSearchPlaceholder: String = "Search customer, order #, product, phone..."
    override val unitsSoldLabel: String = "Units"
    override val totalRevenueLabel: String = "Total Revenue"
    override val tapToExpandReceipt: String = "Tap to unfold receipt"
    override val tapToCollapseReceipt: String = "Tap to fold receipt"
    override val customerLabel: String = "Customer"
    override val phoneLabel: String = "Phone"
    override val addressLabel: String = "Address"
    override val policyNumberLabel: String = "Policy No."
    override val paymentModeLabel: String = "Payment Mode"
    override val totalLabel: String = "TOTAL"
    override val qtyLabel: String = "QTY"
    override val itemLabel: String = "ITEM"
    override val amountLabel: String = "AMOUNT"
    override val officialReceiptBanner: String = "MAGIC LOCK OFFICIAL RECEIPT"
    override val thankYouReceiptFooter: String = "THANK YOU FOR CHOOSING MAGIC LOCK"
    override val myAssignedLeadsTitle: String = "My Assigned Leads"
    override val myAssignedLeadsSubtitle: String = "Live B2B distributor & dealer inquiries assigned to you"
    override val assignedLeadsKpi: String = "Assigned"
    override val followUpKpi: String = "Follow-Up"
    override val closedWonKpi: String = "Closed Won"
    override val pipelineValueKpi: String = "Deal Pipeline"
    override val searchB2bLeadsPlaceholder: String = "Search lead name, ID, state, phone..."
    override val statusNew: String = "New"
    override val statusContacted: String = "Contacted"
    override val statusFollowUp: String = "Follow-Up"
    override val statusClosedWon: String = "Closed Won"
    override val statusLost: String = "Lost"
    override val routingStateAuto: String = "State Auto"
    override val routingPersonalLink: String = "Personal Link"
    override val routingUniversalPool: String = "Universal Pool"
    override val budgetSlabLabel: String = "Budget"
    override val dealAmountLabel: String = "Deal Amount"
    override val updateStatusAction: String = "Update Status"
    override val updateLeadSheetTitle: String = "Update Lead Status & Deal"
    override val selectLeadStatusLabel: String = "Select Status"
    override val dealAmountInputLabel: String = "Deal Amount (₹)"
    override val notesInputLabel: String = "Call / Follow-Up Notes"
    override val notesPlaceholder: String = "Add discussion summary or next step..."
    override val saveLeadUpdate: String = "Save Update"
    override val noB2bLeadsTitle: String = "No assigned B2B leads yet"
    override val noB2bLeadsSubtitle: String = "New B2B leads routed to you will appear here automatically. Tap Refresh to check again."
    override val openAssignedLeadsBanner: String = "My Assigned B2B Leads"
    override val crmLeadsTitle: String = "Meta Ads CRM"
    override val crmFollowUpsTitle: String = "Scheduled Follow-Ups"
    override val crmSubtitle: String = "Track calls, WhatsApp outreach & conversions"
    override val totalLeadsKpi: String = "Total Leads"
    override val attendedKpi: String = "Attended"
    override val unattendedKpi: String = "Unattended"
    override val convertedKpi: String = "Converted"
    override val conversionFunnelTitle: String = "Conversion Funnel"
    override val nextFollowUpLabel: String = "Next Follow-Up"
    override val updateFollowUpButton: String = "Update Follow-Up"
    override val noCrmLeadsTitle: String = "No CRM leads found"
    override val noCrmLeadsSubtitle: String = "Pull or tap Refresh to sync Meta Ads leads."
    override val dealersTabTitle: String = "My Dealers"
    override val dealersTabSubtitle: String = "Sub-dealers registered under your territory"
    override val addDealerButton: String = "Add Dealer"
    override val searchDealersPlaceholder: String = "Search dealer name, code, city, phone..."
    override val totalDealersKpi: String = "Sub-Dealers"
    override val activeGpsKpi: String = "Live GPS"
    override val networkOrdersKpi: String = "Dealer Orders"
    override val noDealersTitle: String = "No sub-dealers added yet"
    override val noDealersSubtitle: String = "Tap Add Dealer to onboard your first dealer under your locked state."
    override val dealerDetailTitle: String = "Dealer Details"
    override val liveLocationPreviewTitle: String = "Live Location Preview"
    override val tapMapToOpenDirections: String = "Tap map to open in Google Maps"
    override val liveGpsBadge: String = "Live GPS"
    override val territoryAreaBadge: String = "Territory Area"
    override val dealerPunchedOrdersTitle: String = "Punched Orders"
    override val dealerNoOrdersYet: String = "This dealer has not punched any orders yet."
    override val addDealerSheetTitle: String = "Add New Dealer"
    override val addDealerSheetSubtitle: String = "Create a sub-dealer under your distributor network. Welcome email with login details will be sent automatically."
    override val fullNameLabel: String = "Full Name *"
    override val aadhaarLabel: String = "Aadhaar Number (12 Digits) *"
    override val aadhaarHint: String = "Enter 12-digit Aadhaar number"
    override val phone10Label: String = "Phone Number (10 Digits) *"
    override val pincodeLabel: String = "Pincode (6 Digits) *"
    override val districtLabel: String = "District *"
    override val stateLockedLabel: String = "State (Locked to Your Territory)"
    override val stateLockedHint: String = "Auto-filled & locked to your Distributor State"
    override val createDealerSubmit: String = "Create Dealer & Send Email"
    override val dealerCreatedEmailNote: String = "Login credentials & Play Store link are emailed automatically."
    override val reportsTitle: String = "Reports & Exports"
    override val salesReportTab: String = "Sales Report"
    override val insuranceReportTab: String = "Insurance Report"
    override val allRecordsTab: String = "All"
    override val pendingTab: String = "Pending"
    override val fromDate: String = "From Date"
    override val toDate: String = "To Date"
    override val clearDateFilter: String = "Clear Date Filter"
    override val downloadReports: String = "Download Reports"
    override val dateRangeFilter: String = "Date Range Filter"
    override val stateLockedPrefix: String = "State Locked"
    override val noMatchingRecords: String = "No matching records found"
    override val exportCsvButton: String = "Export CSV"
    override val exportPdfButton: String = "Export PDF"
    override val matchingRecordsSuffix: String = "records"
    override val newCustomerOrder: String = "New Customer Order"
    override val orderConfirmed: String = "Order Confirmed"
    override val orderPunched: String = "Order Punched!"
    override val addMultipleProducts: String = "Add multiple products"
    override val multiProductsHint: String = "Select multiple Magic Lock items with quantities in one order"
    override val continueNextStep: String = "Continue to next step"
    override val continueToPayment: String = "Continue to Payment"
    override val reviewSummary: String = "Review Summary"
    override val confirmAndPunchOrder: String = "Confirm & Punch Order"
    override val backToDashboard: String = "Back to Dashboard"
    override val orderSummaryTitle: String = "Order & KYC Summary"
    override val receiptSummary: String = "Receipt Summary"
    override val resendEmailPdf: String = "Resend Email PDF"
    override val emailPdfDispatched: String = "Email PDF Dispatched"
    override val selectPaymentMode: String = "Select Payment Mode"
    override val paymentStatus: String = "Payment Status"
    override val orderQuantity: String = "Order Quantity"
    override val productsSelectedSuffix: String = "products selected"
    override val renewPolicyTitle: String = "Renew Insurance Policy"
    override val policyRenewedTitle: String = "Policy Renewed"
    override val validUntilPrefix: String = "Valid until"
    override val renewalPdfEmailedTo: String = "Renewal PDF emailed to"
    override val noOrdersToRenew: String = "No existing orders available for renewal. Punch an order first."
    override val selectOrderLabel: String = "Select Order"
    override val customerEmailForPdfLabel: String = "Customer Email (For Policy PDF) *"
    override val validEmailError: String = "Enter a valid email address"
    override val requiredRenewalEmailHint: String = "Required — renewed insurance PDF will be emailed here"
    override val renewalAmountLabel: String = "Renewal Amount (₹) *"
    override val upiTxnIdLabel: String = "UPI Transaction ID *"
    override val receiptRefOptionalLabel: String = "Receipt Reference (Optional)"
    override val confirmRenewalButton: String = "Confirm Insurance Renewal"
    override val profileTitle: String = "Profile"
    override val digitalIdTitle: String = "Magic Lock Digital ID Card"
    override val idAuthorizedPartner: String = "AUTHORIZED PARTNER"
    override val idBloodGroupLabel: String = "BLOOD GROUP"
    override val idLocationLabel: String = "LOCATION"
    override val idPhoneLabel: String = "PHONE"
    override val idPartnerIdLabel: String = "PARTNER ID"
    override val idScanToVerify: String = "SCAN TO VERIFY"
    override val downloadId: String = "Download ID"
    override val shareId: String = "Share ID"
    override val idSavedSuccess: String = "Digital ID Card PDF saved to Downloads folder."
    override val idSaveFailed: String = "Could not save Digital ID Card PDF."
    override val appearanceSection: String = "Monochrome Peeled Glass Theme"
    override val languageSection: String = "App Language"
    override val languageSubtitle: String = "Choose English or Hindi across the entire app"
    override val securitySection: String = "Security & App Lock"
    override val biometricUnlock: String = "Biometric Unlock"
    override val biometricSubtitle: String = "Use fingerprint or face unlock on app start"
    override val passcodePin: String = "4-Digit Passcode (PIN)"
    override val passcodeSubtitle: String = "Quick unlock with your 4-digit PIN"
    override val lockAppNow: String = "Lock App Now"
    override val lockAppSubtitle: String = "Require PIN or Biometric to re-enter"
    override val changePin: String = "Change 4-Digit PIN"
    override val setupPinTitle: String = "Set 4-Digit Passcode"
    override val setupPinSubtitle: String = "Choose a 4-digit PIN to quickly unlock Magic Lock."
    override val editProfile: String = "Edit Profile"
    override val editProfileSubtitle: String = "Update Photo, Name, Phone, Blood Group, Address"
    override val changeProfilePhoto: String = "Change Profile Photo"
    override val cropRotateTitle: String = "Crop & Rotate Photo"
    override val cropRotateSubtitle: String = "Pinch to zoom, drag to frame, or rotate 90°"
    override val rotateLeft: String = "Rotate Left"
    override val rotateRight: String = "Rotate 90°"
    override val resetCrop: String = "Reset"
    override val circleGuide: String = "Circle"
    override val squareGuide: String = "Square"
    override val dobLabel: String = "Date of Birth"
    override val bloodGroupLabel: String = "Blood Group"
    override val customizeDashboard: String = "Customize Dashboard"
    override val customizeDashboardSubtitle: String = "Choose which KPI cards appear on your home screen"
    override val downloadsTitle: String = "Downloads (Media & Docs)"
    override val downloadsSubtitle: String = "Official Magic Lock videos, brochures & PDF manuals"
    override val changePassword: String = "Change Password"
    override val changePasswordSubtitle: String = "Update your Magic Lock account password"
    override val currentPasswordLabel: String = "Current Password"
    override val updatePasswordButton: String = "Update Password"
    override val broadcastAlerts: String = "Broadcast Alerts"
    override val officialChannelsTitle: String = "Official Magic Lock Channels"
    override val officialChannelsSubtitle: String = "Follow updates, product launches & support on magiclockdc.com"
    override val whatsappSupport: String = "WhatsApp (+91 9167320962)"
    override val signOutConfirmTitle: String = "Sign Out"
    override val signOutConfirmBody: String = "Are you sure you want to sign out?"
    override val saveProfile: String = "Save Profile"
    override val readOnlyAdminNote: String = "Managed by Magic Lock Admin (read-only)"
    override val guestPortalTitle: String = "Guest Customer Portal"
    override val guestPortalSubtitle: String = "Warranty registration, insurance renewal & AI support"
    override val guestWarrantyTab: String = "Warranty"
    override val guestRenewTab: String = "Renew Policy"
    override val guestAskAiTab: String = "Ask AI"
    override val backToLogin: String = "Back to Login"
    override val registerWarrantyButton: String = "Register Warranty"
    override val warrantyRegisteredTitle: String = "Warranty Registered!"
    override val purchaseSourceLabel: String = "Purchase Source"
    override val productModelLabel: String = "Product Model"
    override val serialNumberLabel: String = "Serial Number"
    override val invoiceDateLabel: String = "Purchase / Invoice Date"
    override val alertsCenterTitle: String = "Broadcast Alerts"
    override val noAlertsTitle: String = "No alerts right now"
    override val noAlertsSubtitle: String = "Official announcements from Magic Lock HQ will appear here."
    override val markRead: String = "Mark Read"
    override val readBadge: String = "Read"
    override val noDownloadsTitle: String = "No downloads available"
    override val noDownloadsSubtitle: String = "Brochures, installation videos, and manuals will appear here."
    override val openDownload: String = "Open / Download"
    override val socialGateTitle: String = "Connect with Magic Lock"
    override val socialGateSubtitle: String = "Complete these two quick steps once to unlock your partner portal."
    override val followInstagram: String = "Follow on Instagram"
    override val subscribeYoutube: String = "Subscribe on YouTube"
    override val completedBadge: String = "Completed"
    override val aiQuickQuestions: String = "Quick Questions for Ask Suraksha!!!"
    override val aiListening: String = "Listening..."
    override val aiThinking: String = "Ask Suraksha!!! is thinking..."
    override val aiHighVolumeFallback: String = "Ask Suraksha!!! is experiencing high volume right now. Please try again in a few seconds."
    override val aiInputPlaceholder: String = "Ask about products, warranty, policies..."
    override val aiSpeakPrompt: String = "Tap mic to speak"
}

object HindiAppStrings : AppStrings {
    override val langCode: String = "hi"
    override val appName: String = "मैजिक लॉक"
    override val cancel: String = "रद्द करें"
    override val continueLabel: String = "आगे बढ़ें"
    override val back: String = "वापस"
    override val retry: String = "पुनः प्रयास करें"
    override val refresh: String = "रिफ्रेश करें"
    override val close: String = "बंद करें"
    override val save: String = "सेव करें"
    override val apply: String = "लागू करें"
    override val signOut: String = "साइन आउट"
    override val downloadPdf: String = "PDF डाउनलोड करें"
    override val sharePdf: String = "PDF शेयर करें"
    override val emailPdf: String = "ईमेल PDF"
    override val weekly: String = "साप्ताहिक"
    override val monthly: String = "मासिक"
    override val all: String = "सभी"
    override val pending: String = "बकाया"
    override val paid: String = "भुगतान हो गया"
    override val regular: String = "नियमित"
    override val renewed: String = "नवीनीकृत"
    override val copied: String = "कॉपी हो गया"
    override val call: String = "कॉल करें"
    override val whatsapp: String = "व्हाट्सऐप"
    override val searchPlaceholder: String = "खोजें..."
    override val loading: String = "लोड हो रहा है..."
    override val requiredFieldHint: String = "आवश्यक जानकारी"
    override val emailSending: String = "ईमेल PDF भेजा जा रहा है..."
    override val cash: String = "नकद (Cash)"
    override val upi: String = "UPI"
    override val navHome: String = "होम"
    override val navDealers: String = "डीलर्स"
    override val navReports: String = "रिपोर्ट्स"
    override val navProfile: String = "प्रोफ़ाइल"
    override val navLeads: String = "CRM"
    override val navMyB2bLeads: String = "मेरी लीड्स"
    override val navFollowUps: String = "फॉलो-अप"
    override val askSurakshaTitle: String = "Ask Suraksha!!!"
    override val askSurakshaSubtitle: String = "मैजिक लॉक वॉइस और चैट AI सहायक"
    override val quickActionsTitle: String = "त्वरित कार्य"
    override val quickActionsSubtitle: String = "नया मैजिक लॉक ऑर्डर, बीमा नवीनीकरण या डीलर जोड़ना शुरू करें"
    override val quickActionNewOrder: String = "नया ऑर्डर"
    override val quickActionNewOrderSub: String = "उत्पाद कैटलॉग, KYC सत्यापन, ईमेल PDF और नकद/UPI बिलिंग"
    override val quickActionRenewInsurance: String = "बीमा नवीनीकरण"
    override val quickActionRenewInsuranceSub: String = "निश्चित ₹149 Razorpay भुगतान · त्वरित पॉलिसी सत्यापन व PDF"
    override val quickActionAddDealer: String = "डीलर जोड़ें"
    override val quickActionAddDealerSub: String = "अपने राज्य के अंतर्गत नया सब-डीलर जोड़ें और ऑटो वेलकम ईमेल भेजें"
    override val locationRequiredTitle: String = "लोकेशन अनुमति आवश्यक है"
    override val locationRequiredBody: String = "लॉगिन के समय फ़ील्ड चेक-इन सिंक करने के लिए मैजिक लॉक को सटीक लोकेशन (ACCESS_FINE_LOCATION) की अनुमति चाहिए।"
    override val allowPreciseLocation: String = "सटीक लोकेशन की अनुमति दें"
    override val openAppSettings: String = "ऐप सेटिंग्स खोलें"
    override val loginPortalSubtitle: String = "magiclockdc.com • पार्टनर और ग्राहक पोर्टल"
    override val signInTitle: String = "अपने खाते में साइन इन करें"
    override val signInSubtitle: String = "जारी रखने के लिए अपना पंजीकृत ईमेल और पासवर्ड दर्ज करें।"
    override val emailLabel: String = "ईमेल"
    override val passwordLabel: String = "पासवर्ड"
    override val forgotPassword: String = "पासवर्ड भूल गए?"
    override val signInButton: String = "साइन इन करें"
    override val quickUnlockLabel: String = "त्वरित अनलॉक"
    override val loginWithBiometrics: String = "बायोमेट्रिक से लॉगिन करें"
    override val loginWithPasscode: String = "4-अंकों के पासकोड से लॉगिन करें"
    override val continueAsGuest: String = "गेस्ट ग्राहक के रूप में जारी रखें"
    override val guestWarningTitle: String = "गेस्ट ग्राहक सूचना"
    override val guestWarningBody: String = "नोट: इस विकल्प का उपयोग केवल तभी करें जब आपने उत्पाद Amazon, आधिकारिक वेबसाइट या किसी अन्य स्रोत से खरीदा हो।"
    override val guestWarningDealerBold: String = "डीलर / डिस्ट्रीब्यूटर के लिए: केवल ईमेल और पासवर्ड से लॉगिन करें।"
    override val lightMode: String = "मिनिमल लाइट"
    override val darkMode: String = "डार्क मोड"
    override val forgotPasswordTitle: String = "पासवर्ड रीसेट करें"
    override val forgotPasswordStep1Subtitle: String = "6-अंकों का OTP प्राप्त करने के लिए अपना पंजीकृत ईमेल दर्ज करें।"
    override val forgotPasswordStep2Subtitle: String = "6-अंकों का OTP दर्ज करें और नया पासवर्ड सेट करें।"
    override val sendOtpButton: String = "6-अंकों का OTP भेजें"
    override val otpLabel: String = "6-अंकों का OTP"
    override val newPasswordLabel: String = "नया पासवर्ड"
    override val confirmPasswordLabel: String = "पासवर्ड की पुष्टि करें"
    override val resetPasswordButton: String = "पासवर्ड रीसेट करें"
    override val enterPasscodeTitle: String = "4-अंकों का पासकोड दर्ज करें"
    override val enterPasscodeSubtitle: String = "तुरंत अनलॉक करने के लिए अपना मैजिक लॉक PIN दर्ज करें।"
    override val incorrectPasscodeError: String = "गलत पासकोड। कृपया पुनः प्रयास करें।"
    override val welcomeBackPrefix: String = "वापसी पर स्वागत है,"
    override val appLockSubtitle: String = "बायोमेट्रिक या 4-अंकों के PIN से मैजिक लॉक अनलॉक करें।"
    override val usePasswordInstead: String = "ईमेल और पासवर्ड से साइन इन करें"
    override val biometricPromptTitle: String = "मैजिक लॉक अनलॉक करें"
    override val biometricPromptSubtitle: String = "फ़िंगरप्रिंट या फ़ेस अनलॉक से सत्यापित करें"
    override val usePasscodeInstead: String = "4-अंकों का पासकोड उपयोग करें"
    override val partnerDesk: String = "पार्टनर डेस्क"
    override val dealerNetworkFilter: String = "डीलर नेटवर्क फ़िल्टर"
    override val allNetwork: String = "पूरा नेटवर्क"
    override val myDirect: String = "मेरा डायरेक्ट"
    override val salesOverview: String = "बिक्री विवरण"
    override val networkSalesPulse: String = "नेटवर्क बिक्री पल्स"
    override val recentCustomerOrders: String = "हाल के ग्राहक ऑर्डर"
    override val noOrdersTitle: String = "अभी कोई ऑर्डर नहीं मिला"
    override val noOrdersSubtitle: String = "नया ऑर्डर पंच करने के लिए नीचे + बटन दबाएँ।"
    override val refreshOrders: String = "ऑर्डर रिफ्रेश करें"
    override val kpiTotalSales: String = "कुल बिक्री"
    override val kpiTotalOrders: String = "कुल ऑर्डर"
    override val kpiTopProduct: String = "शीर्ष उत्पाद"
    override val kpiPendingPayments: String = "बकाया भुगतान"
    override val kpiInsuranceRenewed: String = "बीमा नवीनीकृत"
    override val kpiMonthlyTarget: String = "मासिक लक्ष्य"
    override val renewInsurance: String = "बीमा नवीनीकरण"
    override val orderNoLabel: String = "ऑर्डर नं."
    override val customerSearchPlaceholder: String = "ग्राहक, ऑर्डर नं., उत्पाद या फ़ोन खोजें..."
    override val unitsSoldLabel: String = "यूनिट्स"
    override val totalRevenueLabel: String = "कुल बिक्री राशि"
    override val tapToExpandReceipt: String = "पूरी रसीद देखने के लिए टैप करें"
    override val tapToCollapseReceipt: String = "रसीद समेटने के लिए टैप करें"
    override val customerLabel: String = "ग्राहक"
    override val phoneLabel: String = "फ़ोन"
    override val addressLabel: String = "पता"
    override val policyNumberLabel: String = "पॉलिसी नं."
    override val paymentModeLabel: String = "भुगतान माध्यम"
    override val totalLabel: String = "कुल राशि"
    override val qtyLabel: String = "मात्रा"
    override val itemLabel: String = "उत्पाद"
    override val amountLabel: String = "राशि"
    override val officialReceiptBanner: String = "मैजिक लॉक आधिकारिक रसीद"
    override val thankYouReceiptFooter: String = "मैजिक लॉक चुनने के लिए धन्यवाद"
    override val myAssignedLeadsTitle: String = "मेरी असाइन B2B लीड्स"
    override val myAssignedLeadsSubtitle: String = "आपको सौंपी गई लाइव B2B डिस्ट्रीब्यूटर व डीलर पूछताछ"
    override val assignedLeadsKpi: String = "असाइन लीड्स"
    override val followUpKpi: String = "फॉलो-अप"
    override val closedWonKpi: String = "सफल (Won)"
    override val pipelineValueKpi: String = "डील राशि"
    override val searchB2bLeadsPlaceholder: String = "लीड नाम, आईडी, राज्य या फ़ोन खोजें..."
    override val statusNew: String = "नई"
    override val statusContacted: String = "संपर्क हुआ"
    override val statusFollowUp: String = "फॉलो-अप"
    override val statusClosedWon: String = "सफल (Closed Won)"
    override val statusLost: String = "निरस्त (Lost)"
    override val routingStateAuto: String = "स्टेट ऑटो"
    override val routingPersonalLink: String = "पर्सनल लिंक"
    override val routingUniversalPool: String = "यूनिवर्सल पूल"
    override val budgetSlabLabel: String = "बजट"
    override val dealAmountLabel: String = "डील राशि"
    override val updateStatusAction: String = "स्टेटस अपडेट करें"
    override val updateLeadSheetTitle: String = "लीड स्टेटस व डील राशि अपडेट करें"
    override val selectLeadStatusLabel: String = "स्टेटस चुनें"
    override val dealAmountInputLabel: String = "डील राशि (₹)"
    override val notesInputLabel: String = "कॉल / फॉलो-अप नोट्स"
    override val notesPlaceholder: String = "बातचीत का सारांश या अगला कदम लिखें..."
    override val saveLeadUpdate: String = "अपडेट सेव करें"
    override val noB2bLeadsTitle: String = "अभी कोई B2B लीड असाइन नहीं है"
    override val noB2bLeadsSubtitle: String = "आपको सौंपी गई नई B2B लीड्स यहाँ दिखेंगी। जांचने के लिए रिफ्रेश दबाएँ।"
    override val openAssignedLeadsBanner: String = "मेरी असाइन B2B लीड्स देखें"
    override val crmLeadsTitle: String = "मेटा एड्स CRM"
    override val crmFollowUpsTitle: String = "निर्धारित फॉलो-अप"
    override val crmSubtitle: String = "कॉल, व्हाट्सऐप संपर्क और कन्वर्ज़न ट्रैक करें"
    override val totalLeadsKpi: String = "कुल लीड्स"
    override val attendedKpi: String = "संपर्कित"
    override val unattendedKpi: String = "लंबित"
    override val convertedKpi: String = "कन्वर्टेड"
    override val conversionFunnelTitle: String = "कन्वर्ज़न फ़नल"
    override val nextFollowUpLabel: String = "अगला फॉलो-अप"
    override val updateFollowUpButton: String = "फॉलो-अप अपडेट करें"
    override val noCrmLeadsTitle: String = "कोई CRM लीड नहीं मिली"
    override val noCrmLeadsSubtitle: String = "मेटा एड्स लीड्स सिंक करने के लिए रिफ्रेश दबाएँ।"
    override val dealersTabTitle: String = "मेरे डीलर्स"
    override val dealersTabSubtitle: String = "आपके नेटवर्क के अंतर्गत पंजीकृत सब-डीलर्स"
    override val addDealerButton: String = "डीलर जोड़ें"
    override val searchDealersPlaceholder: String = "डीलर नाम, कोड, शहर या फ़ोन खोजें..."
    override val totalDealersKpi: String = "सब-डीलर्स"
    override val activeGpsKpi: String = "लाइव GPS"
    override val networkOrdersKpi: String = "डीलर ऑर्डर"
    override val noDealersTitle: String = "अभी कोई सब-डीलर नहीं जोड़ा गया"
    override val noDealersSubtitle: String = "अपने राज्य के अंतर्गत पहला डीलर जोड़ने के लिए 'डीलर जोड़ें' दबाएँ।"
    override val dealerDetailTitle: String = "डीलर विवरण"
    override val liveLocationPreviewTitle: String = "लाइव लोकेशन प्रीव्यू"
    override val tapMapToOpenDirections: String = "Google Maps में खोलने के लिए मैप पर टैप करें"
    override val liveGpsBadge: String = "लाइव GPS"
    override val territoryAreaBadge: String = "क्षेत्रीय लोकेशन"
    override val dealerPunchedOrdersTitle: String = "डीलर द्वारा पंच किए गए ऑर्डर"
    override val dealerNoOrdersYet: String = "इस डीलर ने अभी कोई ऑर्डर पंच नहीं किया है।"
    override val addDealerSheetTitle: String = "नया डीलर जोड़ें"
    override val addDealerSheetSubtitle: String = "अपने डिस्ट्रीब्यूटर नेटवर्क में नया सब-डीलर जोड़ें। लॉगिन विवरण के साथ वेलकम ईमेल अपने आप भेजा जाएगा।"
    override val fullNameLabel: String = "पूरा नाम *"
    override val aadhaarLabel: String = "आधार नंबर (12 अंक) *"
    override val aadhaarHint: String = "12 अंकों का आधार नंबर दर्ज करें"
    override val phone10Label: String = "फ़ोन नंबर (10 अंक) *"
    override val pincodeLabel: String = "पिनकोड (6 अंक) *"
    override val districtLabel: String = "ज़िला *"
    override val stateLockedLabel: String = "राज्य (आपके क्षेत्र के लिए लॉक)"
    override val stateLockedHint: String = "आपके डिस्ट्रीब्यूटर राज्य पर स्वचालित रूप से लॉक है"
    override val createDealerSubmit: String = "डीलर बनाएँ और ईमेल भेजें"
    override val dealerCreatedEmailNote: String = "लॉगिन विवरण और Play Store लिंक अपने आप ईमेल हो जाएंगे।"
    override val reportsTitle: String = "रिपोर्ट्स और एक्सपोर्ट"
    override val salesReportTab: String = "बिक्री रिपोर्ट"
    override val insuranceReportTab: String = "बीमा रिपोर्ट"
    override val allRecordsTab: String = "सभी"
    override val pendingTab: String = "बकाया"
    override val fromDate: String = "शुरू तारीख"
    override val toDate: String = "अंतिम तारीख"
    override val clearDateFilter: String = "तारीख फ़िल्टर हटाएँ"
    override val downloadReports: String = "रिपोर्ट डाउनलोड करें"
    override val dateRangeFilter: String = "तारीख सीमा फ़िल्टर"
    override val stateLockedPrefix: String = "लॉक्ड राज्य"
    override val noMatchingRecords: String = "कोई रिकॉर्ड नहीं मिला"
    override val exportCsvButton: String = "CSV एक्सपोर्ट करें"
    override val exportPdfButton: String = "PDF एक्सपोर्ट करें"
    override val matchingRecordsSuffix: String = "रिकॉर्ड्स"
    override val newCustomerOrder: String = "नया ग्राहक ऑर्डर"
    override val orderConfirmed: String = "ऑर्डर कन्फर्म हुआ"
    override val orderPunched: String = "ऑर्डर पंच हो गया!"
    override val addMultipleProducts: String = "एक से अधिक उत्पाद जोड़ें"
    override val multiProductsHint: String = "एक ही ऑर्डर में मात्रा के साथ कई मैजिक लॉक आइटम चुनें"
    override val continueNextStep: String = "अगले चरण पर जाएँ"
    override val continueToPayment: String = "भुगतान पर जाएँ"
    override val reviewSummary: String = "सारांश देखें"
    override val confirmAndPunchOrder: String = "कन्फर्म कर ऑर्डर पंच करें"
    override val backToDashboard: String = "डैशबोर्ड पर वापस जाएँ"
    override val orderSummaryTitle: String = "ऑर्डर और KYC सारांश"
    override val receiptSummary: String = "रसीद सारांश"
    override val resendEmailPdf: String = "ईमेल PDF दोबारा भेजें"
    override val emailPdfDispatched: String = "ईमेल PDF भेजा गया"
    override val selectPaymentMode: String = "भुगतान का तरीका चुनें"
    override val paymentStatus: String = "भुगतान स्थिति"
    override val orderQuantity: String = "ऑर्डर मात्रा"
    override val productsSelectedSuffix: String = "उत्पाद चुने गए"
    override val renewPolicyTitle: String = "बीमा पॉलिसी नवीनीकरण"
    override val policyRenewedTitle: String = "पॉलिसी नवीनीकृत हो गई"
    override val validUntilPrefix: String = "वैधता अंतिम तिथि"
    override val renewalPdfEmailedTo: String = "नवीनीकरण PDF इस ईमेल पर भेजा गया:"
    override val noOrdersToRenew: String = "नवीनीकरण के लिए कोई ऑर्डर उपलब्ध नहीं है। पहले एक ऑर्डर पंच करें।"
    override val selectOrderLabel: String = "ऑर्डर चुनें"
    override val customerEmailForPdfLabel: String = "ग्राहक ईमेल (पॉलिसी PDF के लिए) *"
    override val validEmailError: String = "कृपया सही ईमेल पता दर्ज करें"
    override val requiredRenewalEmailHint: String = "आवश्यक — नवीनीकृत बीमा PDF यहाँ ईमेल किया जाएगा"
    override val renewalAmountLabel: String = "नवीनीकरण राशि (₹) *"
    override val upiTxnIdLabel: String = "UPI ट्रांज़ैक्शन आईडी *"
    override val receiptRefOptionalLabel: String = "रसीद संदर्भ (वैकल्पिक)"
    override val confirmRenewalButton: String = "बीमा नवीनीकरण कन्फर्म करें"
    override val profileTitle: String = "प्रोफ़ाइल"
    override val digitalIdTitle: String = "मैजिक लॉक डिजिटल आईडी कार्ड"
    override val idAuthorizedPartner: String = "अधिकृत पार्टनर"
    override val idBloodGroupLabel: String = "ब्लड ग्रुप"
    override val idLocationLabel: String = "स्थान"
    override val idPhoneLabel: String = "फ़ोन"
    override val idPartnerIdLabel: String = "पार्टनर आईडी"
    override val idScanToVerify: String = "सत्यापन हेतु स्कैन करें"
    override val downloadId: String = "ID डाउनलोड"
    override val shareId: String = "ID शेयर"
    override val idSavedSuccess: String = "डिजिटल आईडी कार्ड PDF Downloads फ़ोल्डर में सेव हो गया।"
    override val idSaveFailed: String = "डिजिटल आईडी कार्ड PDF सेव नहीं हो सका।"
    override val appearanceSection: String = "मोनोक्रोम पील्ड ग्लास थीम"
    override val languageSection: String = "ऐप भाषा (Language)"
    override val languageSubtitle: String = "पूरे ऐप के लिए अंग्रेज़ी या हिन्दी चुनें"
    override val securitySection: String = "सुरक्षा और ऐप लॉक"
    override val biometricUnlock: String = "बायोमेट्रिक अनलॉक"
    override val biometricSubtitle: String = "ऐप खोलने पर फ़िंगरप्रिंट या फ़ेस अनलॉक उपयोग करें"
    override val passcodePin: String = "4-अंकों का पासकोड (PIN)"
    override val passcodeSubtitle: String = "4-अंकों के PIN से तुरंत अनलॉक करें"
    override val lockAppNow: String = "ऐप अभी लॉक करें"
    override val lockAppSubtitle: String = "दोबारा खोलने के लिए PIN या बायोमेट्रिक अनिवार्य करें"
    override val changePin: String = "4-अंकों का PIN बदलें"
    override val setupPinTitle: String = "4-अंकों का पासकोड सेट करें"
    override val setupPinSubtitle: String = "मैजिक लॉक तुरंत अनलॉक करने के लिए 4-अंकों का PIN चुनें।"
    override val editProfile: String = "प्रोफ़ाइल संपादित करें"
    override val editProfileSubtitle: String = "फ़ोटो, नाम, फ़ोन, ब्लड ग्रुप और पता अपडेट करें"
    override val changeProfilePhoto: String = "प्रोफ़ाइल फ़ोटो बदलें"
    override val cropRotateTitle: String = "फ़ोटो क्रॉप और रोटेट करें"
    override val cropRotateSubtitle: String = "ज़ूम करने के लिए पिंच करें, खींचकर सेट करें या 90° घुमाएँ"
    override val rotateLeft: String = "बाएँ घुमाएँ"
    override val rotateRight: String = "90° घुमाएँ"
    override val resetCrop: String = "रीसेट"
    override val circleGuide: String = "गोल"
    override val squareGuide: String = "चौकोर"
    override val dobLabel: String = "जन्म तिथि"
    override val bloodGroupLabel: String = "ब्लड ग्रुप"
    override val customizeDashboard: String = "डैशबोर्ड कस्टमाइज़ करें"
    override val customizeDashboardSubtitle: String = "होम स्क्रीन पर दिखने वाले KPI कार्ड चुनें"
    override val downloadsTitle: String = "डाउनलोड्स (मीडिया व दस्तावेज़)"
    override val downloadsSubtitle: String = "आधिकारिक मैजिक लॉक वीडियो, ब्रोशर व PDF मैनुअल"
    override val changePassword: String = "पासवर्ड बदलें"
    override val changePasswordSubtitle: String = "अपने मैजिक लॉक खाते का पासवर्ड बदलें"
    override val currentPasswordLabel: String = "वर्तमान पासवर्ड"
    override val updatePasswordButton: String = "पासवर्ड अपडेट करें"
    override val broadcastAlerts: String = "ब्रॉडकास्ट अलर्ट"
    override val officialChannelsTitle: String = "आधिकारिक मैजिक लॉक चैनल"
    override val officialChannelsSubtitle: String = "magiclockdc.com के अपडेट्स, लॉन्च और सहायता से जुड़ें"
    override val whatsappSupport: String = "WhatsApp (+91 9167320962)"
    override val signOutConfirmTitle: String = "साइन आउट"
    override val signOutConfirmBody: String = "क्या आप वाकई साइन आउट करना चाहते हैं?"
    override val saveProfile: String = "प्रोफ़ाइल सेव करें"
    override val readOnlyAdminNote: String = "मैजिक लॉक एडमिन द्वारा नियंत्रित (केवल पढ़ने योग्य)"
    override val guestPortalTitle: String = "गेस्ट ग्राहक पोर्टल"
    override val guestPortalSubtitle: String = "वारंटी पंजीकरण, बीमा नवीनीकरण और AI सहायता"
    override val guestWarrantyTab: String = "वारंटी"
    override val guestRenewTab: String = "बीमा नवीनीकरण"
    override val guestAskAiTab: String = "AI से पूछें"
    override val backToLogin: String = "लॉगिन पर वापस जाएँ"
    override val registerWarrantyButton: String = "वारंटी पंजीकृत करें"
    override val warrantyRegisteredTitle: String = "वारंटी पंजीकृत हो गई!"
    override val purchaseSourceLabel: String = "खरीद का स्रोत"
    override val productModelLabel: String = "उत्पाद मॉडल"
    override val serialNumberLabel: String = "सीरियल नंबर"
    override val invoiceDateLabel: String = "खरीद / इनवॉइस तिथि"
    override val alertsCenterTitle: String = "ब्रॉडकास्ट अलर्ट"
    override val noAlertsTitle: String = "अभी कोई अलर्ट नहीं है"
    override val noAlertsSubtitle: String = "मैजिक लॉक मुख्यालय की आधिकारिक सूचनाएँ यहाँ दिखेंगी।"
    override val markRead: String = "पढ़ा चिह्नित करें"
    override val readBadge: String = "पढ़ा गया"
    override val noDownloadsTitle: String = "कोई डाउनलोड उपलब्ध नहीं है"
    override val noDownloadsSubtitle: String = "ब्रोशर, इंस्टॉलेशन वीडियो और मैनुअल यहाँ दिखेंगे।"
    override val openDownload: String = "खोलें / डाउनलोड करें"
    override val socialGateTitle: String = "मैजिक लॉक से जुड़ें"
    override val socialGateSubtitle: String = "अपना पार्टनर पोर्टल अनलॉक करने के लिए ये दो छोटे चरण एक बार पूरा करें।"
    override val followInstagram: String = "Instagram पर फ़ॉलो करें"
    override val subscribeYoutube: String = "YouTube पर सब्सक्राइब करें"
    override val completedBadge: String = "पूर्ण"
    override val aiQuickQuestions: String = "Ask Suraksha!!! से झटपट सवाल पूछें"
    override val aiListening: String = "सुन रहे हैं..."
    override val aiThinking: String = "Ask Suraksha!!! सोच रही है..."
    override val aiHighVolumeFallback: String = "अभी सर्वर पर अधिक ट्रैफ़िक है। कृपया कुछ सेकंड बाद पुनः प्रयास करें।"
    override val aiInputPlaceholder: String = "उत्पाद, वारंटी या पॉलिसी के बारे में पूछें..."
    override val aiSpeakPrompt: String = "बोलने के लिए माइक दबाएँ"
}

fun appStringsFor(langCode: String): AppStrings =
    if (langCode.equals("hi", ignoreCase = true)) HindiAppStrings else EnglishAppStrings

val LocalAppStrings = staticCompositionLocalOf<AppStrings> { EnglishAppStrings }

object AppLocale {
    val strings: AppStrings
        @Composable
        @ReadOnlyComposable
        get() = LocalAppStrings.current
}
