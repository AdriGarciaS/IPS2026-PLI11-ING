# 🚜 Ipswich Town F.C. — Management System

> *"Official Management & Operations Platform for Ipswich Town F.C."*

<p align="center">
  <img src="src/main/resources/images/ipswich.png" alt="Ipswich Town F.C. Crest" width="160">
</p>

<p align="center">
  <a href="https://skillicons.dev">
    <img src="https://skillicons.dev/icons?i=java,sqlite,maven,git,idea,eclipse" alt="My Skills" />
  </a>
</p>

---

## 📖 Índice
1. [Sobre el Proyecto](#-sobre-el-proyecto)
2. [Equipo de Desarrollo](#-equipo-de-desarrollo)
3. [Objetivos del Sistema](#-objetivos-del-sistema)
4. [Módulos y Funcionalidades](#-módulos-y-funcionalidades)
5. [Tecnologías y Arquitectura](#-tecnologías-y-arquitectura)
6. [Guía de Estilo Visual](#-guía-de-estilo-visual)
7. [Notas de la Base de Datos](#-notas-de-la-base-de-datos)
8. [Instalación y Configuración](#-instalación-y-configuración)

---

## 🌟 Sobre el Proyecto

**IPS2026-PL11-ING** es el sistema integral de gestión de escritorio para el **Ipswich Town F.C.** ("The Tractor Boys"), desarrollado en **Java Swing** y **SQLite** por el equipo **PL11** para la asignatura de *Ingeniería del Proceso Software (IPS)*.

La plataforma centraliza las operaciones del club en un entorno unificado, abarcando desde la administración de la plantilla y cuerpo técnico hasta la planificación de entrenamientos, gestión de ruedas de prensa y entrevistas, reserva de instalaciones y la tienda oficial de merchandising.

---

## 👥 Equipo de Desarrollo

Proyecto desarrollado para la asignatura Ingeniería del Proceso Software del Grado en Ingeniería Informática (Universidad de Oviedo):

| 👤 Nombre | 📧 Email | 🐱 GitHub |
| :---: | :---: | :---: |
| <img src="https://avatars.githubusercontent.com/patriilaago" width="55" style="border-radius:50%"><br>**Patricia Lago Martín** | `UO294435@uniovi.es` | [![GitHub](https://img.shields.io/badge/GitHub-patriilaago-brightgreen?logo=github)](https://github.com/patriilaago) |
| <img src="https://avatars.githubusercontent.com/reyero-txt" width="55" style="border-radius:50%"><br>**Daniel Reyero Espinedo** | `UO306536@uniovi.es` | [![GitHub](https://img.shields.io/badge/GitHub-reyero--txt-orange?logo=github)](https://github.com/reyero-txt) |
| <img src="https://avatars.githubusercontent.com/AdriGarciaS" width="55" style="border-radius:50%"><br>**Adriana García** | `UO300042@uniovi.es` | [![GitHub](https://img.shields.io/badge/GitHub-AdriGarciaS-blue?logo=github)](https://github.com/AdriGarciaS) |

---

## 🎯 Objetivos del Sistema

- **Centralizar la gestión operativa:** Integrar empleados, prensa, instalaciones y ventas en un único punto de control.
- **Optimizar recursos del club:** Evitar solapamientos de agendas en campos de entrenamiento e itinerarios de ruedas de prensa.
- **Simplificar la interacción corporativa:** Ofrecer una interfaz ágil, moderna e inmersiva adaptada a la identidad visual oficial del Ipswich Town F.C.
- **Cero configuración de base de datos:** Despliegue inmediato mediante base de datos embebida SQLite con regeneración automática de esquemas.

---

## 🚀 Módulos y Funcionalidades

### 1. 👥 Gestión de Personal (`employee`)
- **Alta, modificación y baja de empleados:** Registro completo de jugadores, cuerpo técnico y personal administrativo.
- **Tipificación de roles:** Clasificación por contratos, categorías y estados de actividad dentro del club.

### 2. 📰 Gestión de Entrevistas y Prensa (`interview` / `slots`)
- **Creación de franjas de disponibilidad:** Asignación de *slots* horarios para entrevistas con medios acreditados mediante selecciones interactivas de fecha y hora (`JDateChooser` + tiempo con spinners).
- **Control de conflictos:** Validación automática de solapamientos con sesiones de entrenamiento, partidos o disponibilidad del jugador/entrenador.

### 3. 🏟️ Reserva de Instalaciones (`reservation`)
- **Gestión de campos y espacios:** Asignación de terrenos de juego, gimnasio y salas de prensa del complejo del club.
- **Reservas para externos:** Reserva por horas completas (de 8:00 a 22:00, a 50 €/hora) en los periodos que no usan nuestros equipos. Los entrenamientos y los partidos en casa bloquean la instalación, y también la 1 h 30 posterior; los partidos fuera no bloquean nada.

### 4. 📅 Agendas y Planificación (`schedule`)
- **Control de turnos y eventos:** Cuadrante de horarios de trabajo para técnicos y personal de campo.

### 5. 🛍️ Tienda Oficial de Merchandising (`store`)
- **Catálogo interactivo:** Venta de equipaciones oficiales, productos de merchandising y artículos del club.
- **Caja registradora:** Carrito de compra, desglose de precios y emisión de recibos detallados mediante formateo `MoneyFormat`.

### 6. ⚽ Equipos Deportivos (`team`)
- **Creación de equipos:** Equipos profesionales (primer equipo o filial) o de cantera (juvenil, cadete, infantil, alevín, benjamín y prebenjamín), masculinos o femeninos.
- **Reglas:** Edades por categoría contadas por año (`TeamCategory.java`), mínimo de 7 jugadores (`TeamRules.java`), primer y segundo entrenador obligatorios y personal técnico opcional con su tarea. Un jugador solo puede estar en un equipo.

---

## 💻 Tecnologías y Arquitectura

El proyecto está diseñado bajo un estricto patrón **MVC (Modelo-Vista-Controlador)**:

```text
Directory structure:
└── adrigarcias-ips2026-pli11-ing/
    ├── README.md
    ├── pom.xml
    ├── documentation/
    │   ├── Project_Description.docx
    │   └── ~$S_PLANTILLA.docx
    └── src/
        ├── main/
        │   ├── java/
        │   │   └── com/
        │   │       └── ips2026/
        │   │           └── pl11/
        │   │               ├── App.java
        │   │               ├── controller/
        │   │               │   ├── campaign/
        │   │               │   │   ├── BuyCampaignSharesController.java
        │   │               │   │   ├── CampaignController.java
        │   │               │   │   └── ExternalSharePurchaseController.java
        │   │               │   ├── employee/
        │   │               │   │   └── EmployeeController.java
        │   │               │   ├── gardening/
        │   │               │   │   └── GardeningSessionController.java
        │   │               │   ├── history/
        │   │               │   │   └── SalesHistoryController.java
        │   │               │   ├── injury/
        │   │               │   │   └── InjuryController.java
        │   │               │   ├── interview/
        │   │               │   │   ├── BookInterviewController.java
        │   │               │   │   └── InterviewController.java
        │   │               │   ├── log/
        │   │               │   │   ├── SystemLog.java
        │   │               │   │   └── SystemLogController.java
        │   │               │   ├── market/
        │   │               │   │   ├── SellSharesController.java
        │   │               │   │   └── ShareMarketController.java
        │   │               │   ├── matches/
        │   │               │   │   └── ScheduleMatchController.java
        │   │               │   ├── news/
        │   │               │   │   └── NewsController.java
        │   │               │   ├── reservation/
        │   │               │   │   └── FacilityReservationController.java
        │   │               │   ├── schedule/
        │   │               │   │   ├── DayScheduleController.java
        │   │               │   │   └── WorkScheduleController.java
        │   │               │   ├── seasonpass/
        │   │               │   │   └── SeasonPassController.java
        │   │               │   ├── shareholder/
        │   │               │   │   ├── ShareholderPortalController.java
        │   │               │   │   └── SharesWalletController.java
        │   │               │   ├── slots/
        │   │               │   │   └── InterviewSlotsController.java
        │   │               │   ├── store/
        │   │               │   │   └── StoreSalesController.java
        │   │               │   ├── team/
        │   │               │   │   ├── TeamController.java
        │   │               │   │   └── TeamCreationController.java
        │   │               │   ├── ticket/
        │   │               │   │   ├── MatchTicketController.java
        │   │               │   │   └── SpecialMatchTicketController.java
        │   │               │   └── training/
        │   │               │       └── TrainingSessionController.java
        │   │               ├── data/
        │   │               │   ├── ConexionBD.java
        │   │               │   ├── campaign/
        │   │               │   │   ├── CampaignDAO.java
        │   │               │   │   └── CampaignPurchaseDAO.java
        │   │               │   ├── employee/
        │   │               │   │   └── EmployeeDAO.java
        │   │               │   ├── financialreports/
        │   │               │   │   └── FinancialReportDAO.java
        │   │               │   ├── gardening/
        │   │               │   │   ├── GardeningSessionDAO.java
        │   │               │   │   └── GardeningSessionEmployeeDAO.java
        │   │               │   ├── history/
        │   │               │   │   └── IncomeDAO.java
        │   │               │   ├── injury/
        │   │               │   │   └── InjuryDAO.java
        │   │               │   ├── interview/
        │   │               │   │   ├── InterviewBookingDAO.java
        │   │               │   │   └── InterviewDAO.java
        │   │               │   ├── log/
        │   │               │   │   └── SystemLogDAO.java
        │   │               │   ├── market/
        │   │               │   │   ├── ListingDAO.java
        │   │               │   │   └── MarketDAO.java
        │   │               │   ├── matches/
        │   │               │   │   └── MatchPriceDAO.java
        │   │               │   ├── news/
        │   │               │   │   └── NewsDAO.java
        │   │               │   ├── reservation/
        │   │               │   │   ├── FacilityDAO.java
        │   │               │   │   ├── ReservationDAO.java
        │   │               │   │   └── TeamUseDAO.java
        │   │               │   ├── schedule/
        │   │               │   │   ├── DayScheduleDAO.java
        │   │               │   │   └── WorkScheduleDAO.java
        │   │               │   ├── seasonpass/
        │   │               │   │   └── SeasonPassDAO.java
        │   │               │   ├── shareholder/
        │   │               │   │   ├── MarketPriceDAO.java
        │   │               │   │   ├── ShareholderDAO.java
        │   │               │   │   └── ShareHoldingDAO.java
        │   │               │   ├── slots/
        │   │               │   │   └── InterviewSlotDAO.java
        │   │               │   ├── store/
        │   │               │   │   ├── MerchandiseDAO.java
        │   │               │   │   └── MerchandiseSaleDAO.java
        │   │               │   ├── team/
        │   │               │   │   ├── SportsEmployeeDAO.java
        │   │               │   │   └── TeamDAO.java
        │   │               │   ├── ticket/
        │   │               │   │   ├── MatchDAO.java
        │   │               │   │   └── MatchTicketDAO.java
        │   │               │   └── training/
        │   │               │       └── TrainingSessionDAO.java
        │   │               ├── model/
        │   │               │   ├── campaign/
        │   │               │   │   ├── Campaign.java
        │   │               │   │   ├── CampaignPurchase.java
        │   │               │   │   ├── CampaignPurchaseLimit.java
        │   │               │   │   ├── CampaignStatus.java
        │   │               │   │   └── ShareholderRegistration.java
        │   │               │   ├── employee/
        │   │               │   │   └── Employee.java
        │   │               │   ├── gardening/
        │   │               │   │   └── GardeningSession.java
        │   │               │   ├── history/
        │   │               │   │   ├── Income.java
        │   │               │   │   ├── IncomeType.java
        │   │               │   │   ├── SaleLine.java
        │   │               │   │   └── SalesHistory.java
        │   │               │   ├── injury/
        │   │               │   │   └── Injury.java
        │   │               │   ├── interview/
        │   │               │   │   └── AvailableSlotRecord.java
        │   │               │   ├── log/
        │   │               │   │   ├── LogAction.java
        │   │               │   │   ├── LogFilter.java
        │   │               │   │   ├── LogRecord.java
        │   │               │   │   ├── UserSession.java
        │   │               │   │   └── UserType.java
        │   │               │   ├── market/
        │   │               │   │   ├── CartItem.java
        │   │               │   │   ├── MarketFilter.java
        │   │               │   │   ├── MarketPurchase.java
        │   │               │   │   ├── OwnedShare.java
        │   │               │   │   ├── SaleType.java
        │   │               │   │   ├── ShareCart.java
        │   │               │   │   └── ShareListing.java
        │   │               │   ├── matches/
        │   │               │   │   ├── Match.java
        │   │               │   │   └── MatchCSV.java
        │   │               │   ├── news/
        │   │               │   │   └── NewsArticle.java
        │   │               │   ├── reservation/
        │   │               │   │   ├── CardValidator.java
        │   │               │   │   ├── DayAvailability.java
        │   │               │   │   ├── Facility.java
        │   │               │   │   ├── Reservation.java
        │   │               │   │   ├── ReservationRules.java
        │   │               │   │   ├── TeamUse.java
        │   │               │   │   └── TimeSlot.java
        │   │               │   ├── schedule/
        │   │               │   │   ├── DaySchedule.java
        │   │               │   │   ├── WeeklyShift.java
        │   │               │   │   └── WorkSchedule.java
        │   │               │   ├── seasonpass/
        │   │               │   │   ├── SeasonDateUtils.java
        │   │               │   │   └── SeasonPass.java
        │   │               │   ├── shareholder/
        │   │               │   │   ├── MarketPrice.java
        │   │               │   │   ├── MarketPriceGenerator.java
        │   │               │   │   ├── Shareholder.java
        │   │               │   │   ├── ShareHolding.java
        │   │               │   │   └── SharesWallet.java
        │   │               │   ├── slots/
        │   │               │   │   ├── InterviewSlotRecord.java
        │   │               │   │   └── TeamActivityRecord.java
        │   │               │   ├── store/
        │   │               │   │   ├── Cart.java
        │   │               │   │   ├── CartLine.java
        │   │               │   │   ├── Merchandise.java
        │   │               │   │   └── SaleReceipt.java
        │   │               │   ├── team/
        │   │               │   │   ├── NewTeam.java
        │   │               │   │   ├── SportsEmployee.java
        │   │               │   │   ├── StaffAssignment.java
        │   │               │   │   ├── TeamCategory.java
        │   │               │   │   ├── TeamGender.java
        │   │               │   │   └── TeamRules.java
        │   │               │   ├── ticket/
        │   │               │   │   ├── HomeMatch.java
        │   │               │   │   ├── MatchTicket.java
        │   │               │   │   └── SeatStatus.java
        │   │               │   └── training/
        │   │               │       └── TrainingSession.java
        │   │               ├── service/
        │   │               │   ├── email/
        │   │               │   │   └── EmailController.java
        │   │               │   ├── login/
        │   │               │   │   └── PasswordEncrypting.java
        │   │               │   ├── matches/
        │   │               │   │   └── ScheduleImportMatch.java
        │   │               │   └── pdf/
        │   │               │       └── InvoiceGenerator.java
        │   │               └── view/
        │   │                   ├── campaign/
        │   │                   │   ├── BuyCampaignSharesDialog.java
        │   │                   │   ├── CampaignPhasesDialog.java
        │   │                   │   ├── CampaignPurchaseCompletedDialog.java
        │   │                   │   ├── CampaignsDialog.java
        │   │                   │   ├── CreateCampaignDialog.java
        │   │                   │   ├── ExternalBuySharesDialog.java
        │   │                   │   ├── PhaseStepper.java
        │   │                   │   └── RegisterShareholderDialog.java
        │   │                   ├── common/
        │   │                   │   ├── Branding.java
        │   │                   │   ├── HeaderPanel.java
        │   │                   │   └── MoneyFormat.java
        │   │                   ├── doctor/
        │   │                   │   ├── RegisterInjuryWindow.java
        │   │                   │   └── UpdateInjuryWindow.java
        │   │                   ├── employee/
        │   │                   │   ├── AddEmployeeView.java
        │   │                   │   ├── DeleteEmployeeView.java
        │   │                   │   ├── EmployeeMenuDialog.java
        │   │                   │   └── ModifyEmployeeView.java
        │   │                   ├── financialreports/
        │   │                   │   ├── FinancialReportsMenu.java
        │   │                   │   ├── IncomesBarChartView.java
        │   │                   │   ├── IncomesGlossaryView.java
        │   │                   │   └── IncomesVsOutcomesView.java
        │   │                   ├── gardening/
        │   │                   │   ├── gardener/
        │   │                   │   │   └── ViewGardeningSessions.java
        │   │                   │   └── manager/
        │   │                   │       └── GardeningScheduleWindow.java
        │   │                   ├── history/
        │   │                   │   ├── IncomeTableModel.java
        │   │                   │   ├── SaleDetailsDialog.java
        │   │                   │   ├── SaleLinesTableModel.java
        │   │                   │   └── SalesHistoryDialog.java
        │   │                   ├── interview/
        │   │                   │   ├── BookInterviewDialog.java
        │   │                   │   └── InterviewHubDialog.java
        │   │                   ├── log/
        │   │                   │   ├── LogRecordsTableModel.java
        │   │                   │   └── SystemLogDialog.java
        │   │                   ├── market/
        │   │                   │   ├── CheckoutDialog.java
        │   │                   │   ├── ChooseSharesDialog.java
        │   │                   │   ├── ListingsTableModel.java
        │   │                   │   ├── SellSharesDialog.java
        │   │                   │   ├── ShareCartTableModel.java
        │   │                   │   └── ShareMarketDialog.java
        │   │                   ├── matches/
        │   │                   │   ├── ImportMatchesCSV.java
        │   │                   │   └── ScheduleMatchDialog.java
        │   │                   ├── menu/
        │   │                   │   ├── LoginWindow.java
        │   │                   │   ├── MainWindow.java
        │   │                   │   ├── MenuCardButton.java
        │   │                   │   ├── RoleMenuWindow.java
        │   │                   │   └── mainmenus/
        │   │                   │       ├── CoachMenuWindow.java
        │   │                   │       ├── DirectorOfCommsMenuWindow.java
        │   │                   │       ├── DoctorMenuWindow.java
        │   │                   │       ├── FacilityManagerMenuWindow.java
        │   │                   │       ├── GardenerMenuWindow.java
        │   │                   │       ├── GeneralManagerMenuWindow.java
        │   │                   │       ├── PlayerMenuWindow.java
        │   │                   │       ├── PressOfficerMenuWindow.java
        │   │                   │       ├── ShareholderMenuWindow.java
        │   │                   │       ├── SocialNetworksMenuWindow.java
        │   │                   │       ├── StoreEmployeeMenuWindow.java
        │   │                   │       └── TicketSellerMenuWindow.java
        │   │                   ├── news/
        │   │                   │   ├── NewsCreationDialog.java
        │   │                   │   ├── NewsFeedWindow.java
        │   │                   │   └── NewsMenuDialog.java
        │   │                   ├── reservation/
        │   │                   │   ├── AvailabilityBar.java
        │   │                   │   ├── FacilityReservationWindow.java
        │   │                   │   └── FreePeriodsTableModel.java
        │   │                   ├── sale/
        │   │                   │   └── SalesMenuDialog.java
        │   │                   ├── schedule/
        │   │                   │   ├── DayScheduleWindow.java
        │   │                   │   ├── GMWorkScheduleWindow.java
        │   │                   │   └── NSEWorkScheduleWindow.java
        │   │                   ├── seasonpass/
        │   │                   │   └── PurchaseSeasonPassDialog.java
        │   │                   ├── shareholder/
        │   │                   │   ├── HoldingsTableModel.java
        │   │                   │   ├── ShareIdsDialog.java
        │   │                   │   └── SharesWalletDialog.java
        │   │                   ├── slots/
        │   │                   │   └── CreateInterviewSlotDialog.java
        │   │                   ├── store/
        │   │                   │   ├── CartTableModel.java
        │   │                   │   ├── CatalogTableModel.java
        │   │                   │   └── StoreSalesWindow.java
        │   │                   ├── team/
        │   │                   │   ├── PlayersTableModel.java
        │   │                   │   ├── StaffTableModel.java
        │   │                   │   └── TeamCreationWindow.java
        │   │                   ├── ticket/
        │   │                   │   ├── SeatCell.java
        │   │                   │   ├── SelectMatchDialog.java
        │   │                   │   ├── SellMatchTicketDialog.java
        │   │                   │   └── StandBoardPanel.java
        │   │                   └── training/
        │   │                       └── TrainingSessionWindow.java
        │   └── resources/
        │       └── db/
        │           ├── config.properties
        │           └── schema.sql
        └── test/
            ├── java/
            │   └── com/
            │       └── ips2026/
            │           └── pl11/
            │               ├── AppTest.java
            │               ├── controller/
            │               │   ├── campaign/
            │               │   │   ├── BuyCampaignSharesControllerTest.java
            │               │   │   ├── CampaignControllerTest.java
            │               │   │   └── ExternalSharePurchaseControllerTest.java
            │               │   ├── employee/
            │               │   │   └── EmployeeControllerTest.java
            │               │   ├── history/
            │               │   │   └── SalesHistoryControllerTest.java
            │               │   ├── interview/
            │               │   │   ├── BookInterviewControllerTest.java
            │               │   │   └── InterviewControllerTest.java
            │               │   ├── log/
            │               │   │   ├── SystemLogControllerTest.java
            │               │   │   └── SystemLogTest.java
            │               │   ├── market/
            │               │   │   ├── SellSharesControllerTest.java
            │               │   │   └── ShareMarketControllerTest.java
            │               │   ├── matches/
            │               │   │   └── ScheduleMatchControllerTest.java
            │               │   ├── news/
            │               │   │   └── NewsControllerTest.java
            │               │   ├── reservation/
            │               │   │   └── FacilityReservationControllerTest.java
            │               │   ├── seasonpass/
            │               │   │   └── SeasonPassControllerTest.java
            │               │   ├── shareholder/
            │               │   │   ├── ShareholderPortalControllerTest.java
            │               │   │   └── SharesWalletControllerTest.java
            │               │   ├── slots/
            │               │   │   └── InterviewSlotsControllerTest.java
            │               │   ├── store/
            │               │   │   └── StoreSalesControllerTest.java
            │               │   ├── team/
            │               │   │   └── TeamCreationControllerTest.java
            │               │   └── ticket/
            │               │       ├── MatchTicketControllerTest.java
            │               │       └── SpecialMatchTicketControllerTest.java
            │               ├── data/
            │               │   ├── TestDatabase.java
            │               │   ├── campaign/
            │               │   │   ├── CampaignDAOTest.java
            │               │   │   └── CampaignPurchaseDAOTest.java
            │               │   ├── employee/
            │               │   │   └── EmployeeDAOTest.java
            │               │   ├── financialreports/
            │               │   │   └── FinancialReportDAOTest.java
            │               │   ├── gardening/
            │               │   │   ├── GardeningSessionDAOTest.java
            │               │   │   └── GardeningSessionEmployeeDAOTest.java
            │               │   ├── history/
            │               │   │   └── IncomeDAOTest.java
            │               │   ├── injury/
            │               │   │   └── InjuryDAOTest.java
            │               │   ├── interview/
            │               │   │   ├── InterviewBookingDAOTest.java
            │               │   │   └── InterviewDAOTest.java
            │               │   ├── log/
            │               │   │   └── SystemLogDAOTest.java
            │               │   ├── market/
            │               │   │   ├── ListingDAOTest.java
            │               │   │   └── MarketDAOTest.java
            │               │   ├── matches/
            │               │   │   └── MatchPriceDAOTest.java
            │               │   ├── news/
            │               │   │   └── NewsDAOTest.java
            │               │   ├── reservation/
            │               │   │   └── ReservationDAOsTest.java
            │               │   ├── seasonpass/
            │               │   │   └── SeasonPassDAOTest.java
            │               │   ├── shareholder/
            │               │   │   └── ShareholderDAOsTest.java
            │               │   ├── slots/
            │               │   │   └── InterviewSlotDAOTest.java
            │               │   ├── store/
            │               │   │   ├── MerchandiseDAOTest.java
            │               │   │   └── MerchandiseSaleDAOTest.java
            │               │   ├── team/
            │               │   │   └── TeamDAOsTest.java
            │               │   └── ticket/
            │               │       ├── MatchDAOTest.java
            │               │       └── MatchTicketDAOTest.java
            │               └── model/
            │                   ├── campaign/
            │                   │   ├── CampaignPurchaseLimitTest.java
            │                   │   └── ShareholderRegistrationTest.java
            │                   ├── employee/
            │                   │   └── EmployeeTest.java
            │                   ├── gardening/
            │                   │   └── GardeningSessionTest.java
            │                   ├── history/
            │                   │   └── SalesHistoryTest.java
            │                   ├── injury/
            │                   │   └── InjuryTest.java
            │                   ├── interview/
            │                   │   └── AvailableSlotRecordTest.java
            │                   ├── market/
            │                   │   ├── MarketFilterTest.java
            │                   │   ├── MarketTestData.java
            │                   │   ├── ShareCartTest.java
            │                   │   └── ShareListingTest.java
            │                   ├── matches/
            │                   │   └── MatchCSVTest.java
            │                   ├── news/
            │                   │   └── NewsArticleTest.java
            │                   ├── reservation/
            │                   │   ├── CardValidatorTest.java
            │                   │   └── DayAvailabilityTest.java
            │                   ├── schedule/
            │                   │   ├── DayScheduleTest.java
            │                   │   ├── WeeklyShiftTest.java
            │                   │   └── WorkScheduleTest.java
            │                   ├── seasonpass/
            │                   │   ├── SeasonDateUtilsTest.java
            │                   │   └── SeasonPassTest.java
            │                   ├── shareholder/
            │                   │   ├── MarketPriceGeneratorTest.java
            │                   │   ├── ShareHoldingTest.java
            │                   │   └── SharesWalletTest.java
            │                   ├── slots/
            │                   │   ├── InterviewSlotRecordTest.java
            │                   │   └── TeamActivityRecordTest.java
            │                   ├── store/
            │                   │   └── CartTest.java
            │                   ├── team/
            │                   │   ├── NewTeamTest.java
            │                   │   └── TeamRulesTest.java
            │                   ├── ticket/
            │                   │   ├── HomeMatchTest.java
            │                   │   └── MatchTicketTest.java
            │                   └── training/
            │                       └── TrainingSessionTest.java
            └── resources/
                └── db/
                    └── config.properties


```

---

## 🎨 Guía de Estilo Visual

Toda la aplicación utiliza la paleta oficial del **Ipswich Town F.C.** integrada mediante el motor Swing Nimbus en `Branding.java`:

* **Royal Blue (`#0044AA`):** Azul base corporativo para títulos, bordes y encabezados.
* **Crest Crimson Red (`#DE2C37`):** Rojo carmesí para detalles de acento, bordes activos y estados destructivos (`dangerMode`).
* **Dark Navy (`#002C6E`):** Azul marino oscuro para contrastes y estados de selección (*hover*).

---

## 🗄️ Notas de la Base de Datos

* **Género de los empleados:** la columna `gender` de `employees` es obligatoria (`MALE` / `FEMALE`) y se pide en los formularios de alta y modificación. Los equipos son solo masculinos o femeninos y sus jugadores deben tener el género del equipo.
* **Entrenamientos y partidos:** cada entrenamiento (`trainings`) indica la instalación que usa (`facility_id`, obligatoria). Cada partido (`matches`) indica si se juega en nuestro campo (`is_home` = 1, con `facility_id` obligatoria) o en el del rival (`is_home` = 0, sin instalación). Ambos se asocian a un equipo con `team_id`.
* **Datos de ejemplo:** `data.sql` usa fechas relativas al día actual. Si cambian las tablas, hay que **borrar la carpeta `data/`** para que la base de datos se vuelva a crear.

---

## ⚙️ Instalación y Configuración

### Requisitos Previos

* **JDK 21** (Java Development Kit).
* **Maven 3.9+** (integrado automáticamente en IntelliJ IDEA y Eclipse).
* **Git** para clonar el repositorio.

### Pasos para Ejecutar

#### Opción A: Desde Terminal con Maven

```bash
# 1. Compilar el código
mvn compile

# 2. Ejecutar los tests unitarios e integrados
mvn test

# 3. Generar el archivo .jar ejecutable
mvn package

# 4. Ejecutar la aplicación
java -jar target/IPS2026-PL11-ING.jar

```

#### Opción B: Desde IntelliJ IDEA

```bash
1. Ve a `File` → `Open...` y selecciona la carpeta raíz del proyecto (donde está el `pom.xml`).
2. IntelliJ detectará automáticamente que es un proyecto Maven y descargará las dependencias necesarias.
3. Abre `src/main/java/com/ips2026/pl11/App.java` y haz clic en el botón de ejecución (**▶**) situado al lado del método `main`.
```

#### Opción C: Desde Eclipse

```bash
1. Ve a `File` → `Import...` → `Maven` → `Existing Maven Projects`.
2. Selecciona la carpeta raíz del proyecto y haz clic en `Finish`.
3. Eclipse descargará las dependencias automáticamente.
4. Haz clic derecho sobre `App.java` → `Run As` → `Java Application`.

```
