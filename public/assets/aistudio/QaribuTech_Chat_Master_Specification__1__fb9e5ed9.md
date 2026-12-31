# QaribuTech Chat

## Master Product, Engineering and Google AI Studio Implementation Specification

**Product owner:** QaribuTech\
**Working identifier:** `QaribuTechChat`\
**Customer-facing app name:** To be decided\
**Primary platform:** Native Android\
**Deployment model:** Hybrid cloud and self-hosted\
**Security model:** End-to-end encryption (E2EE) by default for private
conversations\
**Status:** Product direction and architecture consolidated

------------------------------------------------------------------------

# Part I --- Product Vision

## 1. Product definition

QaribuTech Chat is a premium messaging and social communication platform
combining private messaging, group collaboration, public and private
communities, social discovery, media sharing, and real-time audio/video
communication.

The product takes inspiration from the simplicity of WhatsApp,
flexibility of Telegram, community experience of Discord, and social
discovery capabilities of modern platforms. These are functional
inspirations only; the product must have its own identity, interaction
design, and visual language.

### Core principles

1.  Communication comes first.
2.  Privacy is built into the architecture.
3.  Offline functionality is a first-class capability.
4.  The user experience must be premium, responsive, accessible, and
    intuitive.
5.  Features must work end-to-end; visual placeholders must never be
    presented as completed functionality.
6.  Cloud and self-hosted deployments must share the same application
    architecture and API contracts.
7.  Major modules must be independently maintainable.
8.  Future platform expansion must not require rebuilding the backend.
9.  Security and reliability take priority over shortcuts.
10. The final app name remains configurable until selected.

## 2. Product modules

1.  **Identity and authentication:** registration, login, profiles,
    devices, sessions, and account recovery.
2.  **Private messaging:** one-to-one conversations, E2EE, receipts,
    reactions, replies, and media.
3.  **Group messaging:** groups, administrators, membership,
    permissions, and group encryption.
4.  **Communities and chatrooms:** public/private communities, rooms,
    discovery, moderators, and announcements.
5.  **Voice and video:** one-to-one and group calls using WebRTC.
6.  **Media and files:** images, videos, documents, audio, voice notes,
    and encrypted attachments.
7.  **Social presence:** online status, activity, profiles, contacts,
    and discovery.
8.  **Notifications:** push notifications, mentions, delivery events,
    and preferences.
9.  **Privacy and security:** E2EE, key management, blocking, device
    verification, and account protection.
10. **Music and DJ communities:** music requests, synchronized playback,
    and room controls.
11. **Administration:** moderation, operational management, analytics,
    and audit trails.
12. **Platform infrastructure:** deployment, monitoring, scaling,
    backups, and integrations.

Music/DJ functionality is an optional community extension and must not
interfere with ordinary messaging.

# Part II --- Android Product Experience

## 3. Onboarding and authentication

Implement:

-   Branded launch screen and animated logo reveal.
-   Configurable app name, tagline, and branding.
-   Optional company/founder attribution on the appropriate branding
    screen.
-   Onboarding illustrations and smooth transitions.
-   Email and phone authentication.
-   OTP verification.
-   Google sign-in.
-   Password recovery.
-   Device registration and management.
-   Secure session management.
-   Account recovery and authenticated device linking.
-   Profile setup.

The final customer-facing app name must be configurable through a
central branding layer, not hardcoded throughout the project.

## 4. Main navigation

Use a refined floating navigation system with four primary destinations:

1.  Chats
2.  Communities
3.  Discover
4.  Profile

Calls, settings, notifications, and other screens should be accessible
through contextual actions and appropriate secondary navigation.

## 5. Chats

The main chat screen must include:

-   Search.
-   Recent conversations.
-   Pinned conversations.
-   Unread counts.
-   Online contact indicators.
-   Group avatar stacks.
-   Last-message previews.
-   Message timestamps.
-   Muted conversation indicators.
-   Archived conversations.
-   New-chat action.
-   Filters for unread, groups, and direct messages.

Conversation items should have generous spacing, clear hierarchy, and
accessible touch targets.

## 6. Conversation interface

Required functionality:

-   Text and supported rich-content messages.
-   Emoji and reactions.
-   Replies and forwarding.
-   Editing and deletion.
-   Pinning and unpinning.
-   Copying message text.
-   Message selection.
-   Voice notes.
-   Image, video, audio, and document sharing.
-   Delivery and read receipts.
-   Typing indicators.
-   Disappearing messages.
-   Message search.
-   Conversation-specific media gallery.
-   Draft persistence.
-   Message reporting.

Present message actions through contextual menus and long-press
interactions rather than permanently displaying many buttons beside
every message.

## 7. Group messaging

Implement:

-   Group creation.
-   Group images and descriptions.
-   Member invitations and invite links.
-   Join requests.
-   Group administrators.
-   Custom member permissions.
-   Member removal.
-   Announcements.
-   Pinned messages.
-   Group information.
-   Group-level privacy.
-   Group encryption and appropriate membership key rotation.

## 8. Communities and chatrooms

Communities are a distinct product feature, not merely renamed group
chats.

Support:

-   Public and private communities.
-   Discoverable and unlisted rooms.
-   Multiple rooms per community.
-   Text, announcement, and discussion channels.
-   Room owners and moderators.
-   Room-specific permissions.
-   Invitations and access codes.
-   Community profiles and member directories.
-   Community and room search.
-   Reporting and moderation.
-   Ownership transfer.

## 9. Voice and video

Use WebRTC for actual media communication.

Implement:

-   One-to-one voice calls.
-   One-to-one video calls.
-   Group calls.
-   Incoming and outgoing call interfaces.
-   Accept/reject controls.
-   Speaker and microphone controls.
-   Camera switching and video toggles.
-   Connection-quality indicators.
-   Call history and missed calls.
-   Push-based incoming call notifications.
-   Reconnection after network interruption.
-   Configurable STUN/TURN infrastructure.
-   Authenticated call signaling.

Do not create fake call screens whose controls only animate without
establishing real media sessions.

## 10. Profiles and discovery

Profiles should support:

-   Unique usernames.
-   Display names.
-   Profile photographs and cover images.
-   Bios and custom status.
-   Online, away, busy, and invisible presence.
-   Last-seen privacy.
-   Contacts and optional following relationships.
-   Shared communities and mutual connections.
-   Profile sharing.
-   QR-based profile discovery.
-   User blocking.

Discovery should support people, groups, communities, and public rooms,
with privacy-aware search and anti-spam protections.

## 11. Music and DJ communities

This is a modular, optional community experience.

Support:

-   Music request submission.
-   Request queues.
-   DJ/host roles.
-   Playback-session management.
-   Synchronized playback position.
-   Host-controlled playback.
-   Queue management.
-   Room-specific music permissions.
-   Session announcements.

Use lawful audio sources and provider-authorized integrations. Do not
implement unauthorized downloading or redistribution of copyrighted
music.

# Part III --- Design System

## 12. Visual identity

The product must follow the established QaribuTech visual direction:
premium, clean, mobile-first, distinctive, and restrained.

It should not look like a generic shadcn dashboard, a basic Bootstrap
application, a copied WhatsApp interface, or an unmodified Material 3
template.

Use a custom Jetpack Compose design system built on Material 3
primitives.

### Light theme palette

  Token              Color
  ------------------ -----------
  Primary burgundy   `#72283F`
  Dark burgundy      `#521A2C`
  Coral              `#E77B75`
  Background         `#F8F6F1`
  Surface            `#FFFFFF`
  Primary text       `#29252A`
  Secondary text     `#85818A`
  Mint accent        `#A9DCCB`
  Border             `#EAE5E0`

### Dark theme palette

  Token              Color
  ------------------ -----------
  Background         `#08090D`
  Surface            `#15161C`
  Elevated surface   `#20212A`
  Primary            `#A94A67`
  Coral              `#E77B75`
  Primary text       `#FFFFFF`
  Secondary text     `#AAA6B0`

### Typography and components

-   Typography: Manrope or Plus Jakarta Sans.
-   Icons: consistent Lucide-inspired icon language, implemented with
    suitable Android vector assets or Material Symbols.
-   Primary surface radii: approximately 18--24dp.
-   Compact controls: approximately 12--16dp.
-   Minimum interactive touch target: 48dp.
-   Use subtle shadows, selective glassmorphism, and controlled blur.
-   Avoid excessive gradients, neon glows, decorative elements, and
    oversized controls.

Create reusable tokens for colors, typography, spacing, elevation,
radii, component states, and motion.

### Theme support

Implement:

-   Light mode.
-   Dark mode.
-   System default.
-   True AMOLED black mode.
-   Multiple configurable accent palettes.
-   Persistent theme preferences.
-   Accessible contrast.
-   Optional dynamic color without allowing it to override the brand
    palette unexpectedly.

### Reusable UI components

Create reusable components for:

-   Conversation cards.
-   Message bubbles.
-   Avatars and avatar stacks.
-   Status indicators.
-   Floating navigation.
-   Bottom sheets and dialogs.
-   Contextual menus.
-   Message reactions.
-   Attachment previews.
-   Voice waveforms.
-   Call controls.
-   Search fields.
-   Loading skeletons.
-   Empty and error states.
-   Offline banners.
-   Settings rows.
-   Profile headers.

## 13. Animation and interaction

Use motion as part of the product experience, not merely decoration.

  -----------------------------------------------------------------------
  Technology                          Purpose
  ----------------------------------- -----------------------------------
  Jetpack Compose Animation           Native transitions, gestures, and
                                      animated layouts

  Lottie                              Onboarding and selected empty-state
                                      illustrations

  Rive                                Interactive illustrations where
                                      justified

  Jitter                              Branded promotional motion assets

  Motion principles                   Spring physics and interaction
                                      timing

  GSAP                                Future web client or marketing
                                      experience only
  -----------------------------------------------------------------------

Implement:

-   Branded launch transition.
-   Smooth onboarding.
-   Message arrival animations.
-   Reaction animations.
-   Long-press contextual menus.
-   Interactive voice waveform.
-   Recording indicators.
-   Profile expansion.
-   Shared-element and navigation transitions where appropriate.
-   Call connection states.
-   Loading skeletons.
-   Offline and reconnection indicators.

Respect Android reduced-motion and accessibility preferences.

# Part IV --- Technical Architecture

## 14. Android architecture

Use native Kotlin, Jetpack Compose, Clean Architecture, and MVVM.

### Layers

**Presentation** - Jetpack Compose UI. - ViewModels. - Navigation. -
Lifecycle-aware UI state.

**Domain** - Use cases. - Business rules. - Domain models. - Repository
contracts.

**Data** - Repositories. - Room database. - API clients. - Encryption
adapters. - Cache.

**Infrastructure adapters** - Cloud backend. - Self-hosted backend. -
Push notifications. - Object storage. - WebRTC.

### Recommended Android stack

  Component              Technology
  ---------------------- ----------------------------------------
  Language               Kotlin
  UI                     Jetpack Compose
  Components             Material 3 + custom design system
  Architecture           Clean Architecture + MVVM
  Dependency injection   Hilt
  Async                  Coroutines + Flow
  Local database         Room
  Preferences            DataStore
  Networking             Ktor Client or Retrofit
  Serialization          Kotlin Serialization
  Navigation             Navigation Compose
  Images                 Coil
  Background jobs        WorkManager
  Push                   Firebase Cloud Messaging
  Encryption             Audited Signal Protocol implementation
  Calls                  WebRTC
  Tests                  JUnit, MockK, Compose UI tests

Use ViewModels and repository interfaces. Separate domain models,
database entities, and API DTOs. Avoid giant ViewModels and monolithic
UI files.

## 15. Hybrid backend architecture

The product must support two deployment profiles with identical API
contracts and protocol behavior.

### Cloud deployment

-   Managed application hosting.
-   Managed PostgreSQL.
-   Managed object storage.
-   Managed cache where appropriate.
-   Firebase Cloud Messaging.
-   Monitoring and backups.

### Self-hosted deployment

-   Docker deployment.
-   PostgreSQL.
-   Redis.
-   S3-compatible storage.
-   API backend.
-   WebSocket gateway.
-   Background workers.
-   Reverse proxy.
-   TURN infrastructure.
-   Monitoring and backups.

### Backend components

1.  API gateway.
2.  Identity and authentication.
3.  User and profile service.
4.  Device and session management.
5.  Messaging service.
6.  Conversation and group service.
7.  Community and room service.
8.  Presence service.
9.  Notification service.
10. Media service.
11. Call signaling service.
12. Moderation service.
13. Administration service.
14. Analytics service.
15. Background processing workers.

Start with a modular monolith with explicit module boundaries and event
contracts. Extract services only when scaling or operational needs
justify it. Avoid premature microservice complexity.

### Recommended infrastructure

  Component                Technology
  ------------------------ --------------------------------------
  Backend runtime          Kotlin/Ktor
  API                      REST + WebSocket
  Database                 PostgreSQL
  Cache/presence           Redis
  Event delivery           Transactional outbox + worker
  Object storage           S3-compatible
  Cloud deployment         Containerized managed infrastructure
  Self-hosted deployment   Docker Compose initially
  Media processing         FFmpeg workers
  Reverse proxy            Caddy or Nginx
  Monitoring               OpenTelemetry + Prometheus + Grafana
  Error tracking           Sentry-compatible integration
  Push                     Firebase Cloud Messaging
  Calls                    WebRTC + STUN/TURN

Use Kotlin/Ktor as the selected backend default to keep the primary
implementation in the Kotlin ecosystem. Do not implement two backend
stacks in parallel without an approved architectural reason.

## 16. End-to-end encryption

E2EE is a security-critical requirement.

Use an established, independently reviewed Signal Protocol
implementation or maintained compatible library with an appropriate
Android integration. Do not invent cryptographic algorithms or
protocols.

Implement:

-   Identity key pairs.
-   Signed prekeys.
-   One-time prekeys.
-   Session establishment.
-   Double Ratchet messaging.
-   Per-device identity and sessions.
-   Group encryption using an established group protocol where
    available.
-   Device verification.
-   Safety numbers or equivalent verification.
-   Key rotation.
-   Authenticated device linking.
-   Secure local key storage.
-   Forward secrecy.
-   Post-compromise security.

Private message plaintext must be encrypted before leaving the sender's
device. The server relays ciphertext and routing metadata without access
to private message plaintext.

### Encrypted media

-   Encrypt media locally before upload.
-   Store encrypted blobs on the server.
-   Send decryption keys only inside encrypted messages to authorized
    recipients.
-   Never expose attachment keys through public URLs, logs, analytics,
    or notification payloads.

### Important E2EE constraints

-   Push notifications must not contain plaintext private messages by
    default.
-   Server-side search cannot index plaintext E2EE messages.
-   Moderation cannot silently read private message contents.
-   Account recovery must not claim to restore inaccessible encryption
    keys.
-   Multi-device linking requires authenticated device authorization.
-   Group membership changes require appropriate cryptographic key
    updates.
-   Encrypted backups need a separately designed recovery-key strategy.
-   Metadata such as timestamps, routing information, and network
    addresses may remain visible unless additional privacy measures are
    implemented.
-   Public and moderated rooms must be clearly distinguished from E2EE
    private conversations.

Do not claim E2EE is functional until interoperability tests prove that
independently provisioned devices can encrypt and decrypt correctly.

## 17. Database architecture

Use PostgreSQL as the primary relational database.

### Core tables

  Table                    Purpose
  ------------------------ ------------------------------------
  `users`                  Accounts and identities
  `user_profiles`          Display names, bios, images
  `user_settings`          Preferences and privacy
  `devices`                Registered devices
  `sessions`               Authentication sessions
  `identity_keys`          Public identity-key records
  `prekeys`                Public prekey distribution
  `conversations`          Conversation metadata
  `conversation_members`   Participants and permissions
  `messages`               Encrypted message envelopes
  `message_attachments`    Encrypted media references
  `message_receipts`       Delivery and read status
  `message_reactions`      Reactions
  `message_edits`          Edit event history
  `groups`                 Group information
  `group_members`          Group membership
  `communities`            Community information
  `chatrooms`              Room information
  `room_members`           Room membership
  `room_roles`             Moderation and permissions
  `room_invites`           Invitations
  `calls`                  Call metadata
  `call_participants`      Call membership
  `notifications`          Notification records
  `reports`                User/content reports
  `moderation_actions`     Administrative actions
  `blocked_users`          Blocking relationships
  `dj_requests`            Music requests
  `playback_sessions`      Shared playback state
  `audit_events`           Security and administrative events

### Database engineering requirements

-   UUID-based identifiers.
-   Foreign-key integrity.
-   Appropriate indexes and unique constraints.
-   Transactional writes.
-   Versioned migrations.
-   Soft deletion where justified.
-   Retention policies.
-   Pagination.
-   Idempotency keys.
-   Optimistic concurrency where applicable.
-   Transactional outbox for reliable event publication.
-   No plaintext E2EE messages in backend tables.
-   No private cryptographic keys in ordinary database fields.

Important indexes include conversation ID plus message creation time,
user ID plus activity, conversation membership, normalized username,
room membership, and notification recipient plus creation time.

## 18. Realtime communication

Use authenticated WebSocket connections.

Supported event types:

-   `message.created`
-   `message.updated`
-   `message.deleted`
-   `message.delivered`
-   `message.read`
-   `message.reaction`
-   `conversation.updated`
-   `member.joined`
-   `member.left`
-   `typing.started`
-   `typing.stopped`
-   `presence.updated`
-   `call.incoming`
-   `call.accepted`
-   `call.rejected`
-   `call.ended`
-   `room.updated`

Implement:

-   Per-conversation authorization.
-   Event identifiers and deduplication.
-   Ordering rules.
-   Reconnect handling.
-   Exponential backoff.
-   Transactional outbox.
-   Reliable event publication.
-   Ephemeral typing and presence events.

A successful WebSocket send is not proof of message delivery.

## 19. Offline-first operation

Use Room for persistent local conversation data.

Implement:

-   Cached conversations.
-   Cached messages.
-   Pending outgoing message queue.
-   Local drafts.
-   Retry handling.
-   Upload and download queues.
-   Reconnection detection.
-   Event reconciliation.
-   Conflict handling.
-   Local notification state.
-   Background synchronization.

Message states must distinguish:

1.  Pending.
2.  Sending.
3.  Sent to server.
4.  Delivered.
5.  Read.
6.  Failed.

Maintain consistent state after process termination and device restart.
Never mark a message delivered merely because it was written to the
local database.

## 20. Media and attachments

Support:

-   JPEG, PNG, WebP.
-   MP4 and supported video formats.
-   PDF.
-   Office documents.
-   Audio files.
-   Voice notes.
-   Multiple attachments.

Requirements:

-   File-type and MIME validation.
-   Size limits.
-   Safe upload handling.
-   Thumbnail generation.
-   Image compression.
-   Resumable uploads.
-   Encrypted uploads.
-   Download progress and cancellation.
-   Attachment access authorization.
-   Secure temporary-file handling.
-   Storage quotas.
-   Malware scanning where compatible with the privacy model.

Never log encryption keys or sensitive attachment URLs.

## 21. Notifications

Implement:

-   New-message notifications.
-   Group mentions.
-   Direct mentions.
-   Call notifications.
-   Missed calls.
-   Community invitations.
-   Join requests.
-   Moderation notifications.
-   Security notifications.
-   Granular preferences and quiet hours.

For E2EE conversations, use generic notifications by default. Optional
previews must be handled locally and must not send plaintext to FCM.

## 22. Administration and moderation

Create an administrative architecture that can later support a dedicated
web console.

Capabilities:

-   User management.
-   Account suspension and appeals.
-   Community and group moderation.
-   Report queues.
-   Moderator roles.
-   Rate-limit management.
-   Abuse detection.
-   Storage and service health.
-   Delivery metrics.
-   Registration and active-user analytics.
-   Operational audit trails.

Enforce server-side authorization for every administrative action.
Private E2EE message content must remain inaccessible to infrastructure
administrators.

# Part V --- Repository and Delivery

## 23. Monorepo structure

``` text
qaributech-chat/
├── android/
│   ├── app/
│   ├── core/
│   │   ├── common/
│   │   ├── designsystem/
│   │   ├── navigation/
│   │   ├── network/
│   │   ├── database/
│   │   ├── security/
│   │   ├── encryption/
│   │   ├── media/
│   │   └── testing/
│   ├── feature/
│   │   ├── onboarding/
│   │   ├── authentication/
│   │   ├── home/
│   │   ├── conversations/
│   │   ├── messaging/
│   │   ├── groups/
│   │   ├── communities/
│   │   ├── chatrooms/
│   │   ├── profiles/
│   │   ├── discovery/
│   │   ├── calls/
│   │   ├── notifications/
│   │   ├── settings/
│   │   └── administration/
│   └── shared/
├── backend/
│   ├── src/
│   │   ├── modules/
│   │   ├── api/
│   │   ├── websocket/
│   │   ├── workers/
│   │   ├── security/
│   │   └── infrastructure/
│   ├── migrations/
│   └── tests/
├── contracts/
│   ├── openapi/
│   ├── websocket/
│   └── schemas/
├── infrastructure/
│   ├── docker/
│   ├── cloud/
│   ├── selfhosted/
│   ├── monitoring/
│   └── backups/
├── docs/
│   ├── architecture/
│   ├── security/
│   ├── api/
│   └── deployment/
├── scripts/
├── .github/
│   └── workflows/
├── docker-compose.yml
└── README.md
```

This is the target structure. Preserve clear module boundaries without
creating unnecessary Gradle modules or backend services prematurely.

## 24. Implementation roadmap

  -----------------------------------------------------------------------
  Phase                               Deliverables
  ----------------------------------- -----------------------------------
  1\. Foundation                      Repository, build, design system,
                                      navigation, themes

  2\. Identity                        Authentication, profiles, sessions,
                                      devices

  3\. Security                        Identity keys, prekeys, encrypted
                                      sessions

  4\. Messaging                       Direct messaging, WebSockets,
                                      receipts, offline support

  5\. Groups                          Membership, roles, group encryption

  6\. Media                           Encrypted attachments and transfer
                                      management

  7\. Communities                     Rooms, discovery, moderation

  8\. Presence                        Online states, typing,
                                      notifications

  9\. Calls                           WebRTC voice and video

  10\. Advanced                       Music/DJ, analytics, administration

  11\. Production                     Security audits, testing,
                                      deployment
  -----------------------------------------------------------------------

## 25. Acceptance criteria

The application is not production-ready merely because screens render.

A release candidate must demonstrate:

1.  Registration and authentication work.
2.  Users can discover and connect with each other.
3.  Two users can exchange genuinely encrypted messages.
4.  Authorized devices can decrypt messages.
5.  Delivery and read states are accurate.
6.  Conversations survive application restarts.
7.  Messages synchronize after reconnecting.
8.  Encrypted attachments work.
9.  Group membership changes update cryptographic access.
10. Communities and permissions work on the backend.
11. Voice and video calls work between supported devices.
12. Push notifications work.
13. Blocking and reporting work.
14. Self-hosted deployment works independently of the cloud profile.
15. Automated tests pass.
16. No critical unresolved security vulnerabilities remain.

## 26. Recommended implementation defaults

  -----------------------------------------------------------------------
  Decision                            Default
  ----------------------------------- -----------------------------------
  Backend language                    Kotlin + Ktor

  API style                           REST + WebSockets

  Backend architecture                Modular monolith

  Database                            PostgreSQL

  Cache and presence                  Redis

  Deployment                          Docker Compose + cloud containers

  Encryption                          Established Signal Protocol
                                      implementation

  Calls                               WebRTC

  Storage                             S3-compatible

  Android minimum                     Android 10 / API 29, subject to
                                      dependency compatibility

  Build system                        Gradle Kotlin DSL

  CI/CD                               GitHub Actions
  -----------------------------------------------------------------------

The Android minimum SDK and dependency compatibility must be verified
during project setup. Do not silently lower security or dependency
requirements to make a build pass.

## 27. Development workflow

1.  **Google AI Studio:** establish architecture, generate
    implementation in controlled phases, and maintain an implementation
    matrix.
2.  **Android Studio:** open and compile the native Android project,
    resolve Gradle dependencies, and test on emulators and physical
    devices.
3.  **Backend development:** start PostgreSQL, Redis, and backend
    services locally using Docker Compose.
4.  **Integration testing:** connect at least two independent Android
    devices and verify encrypted messaging, synchronization,
    notifications, and calls.
5.  **Release:** generate signed APK/AAB builds, deploy the backend, and
    complete security and performance testing.

Google AI Studio can assist with source generation, but a native APK
must be compiled and verified using the Android Gradle toolchain. A
generated preview is not proof of a working native application.

------------------------------------------------------------------------

# Part VI --- Google AI Studio Master Build Prompt

The following prompt is intended to be supplied to Google AI Studio as
the implementation contract.

## 28. Master prompt

### ROLE AND OBJECTIVE

Act as a principal Android architect, senior Kotlin engineer, backend
engineer, security engineer, product designer, UX architect, and DevOps
engineer.

Build a complete, production-oriented native Android messaging and
social communication platform under the QaribuTech brand.

The final application name is intentionally undecided. Use a
configurable application identity and a temporary internal working
identifier of `QaribuTechChat`. Do not permanently hardcode a
customer-facing product name.

Build the Android application, backend, database, API contracts,
realtime messaging, encryption, infrastructure, testing, and deployment
documentation.

This is a complete communication product, not a static UI prototype.

### FIXED PRODUCT DECISIONS

-   Product identity: QaribuTech.
-   Application name: Configurable; final name to be selected later.
-   Platform: Native Android first.
-   Language: Kotlin.
-   UI: Jetpack Compose.
-   Architecture: Clean Architecture + MVVM.
-   Backend: Hybrid cloud and self-hosted.
-   Encryption: End-to-end encryption by default for private
    conversations.
-   Database: PostgreSQL.
-   Local database: Room.
-   Realtime communication: WebSockets.
-   Media: S3-compatible object storage.
-   Voice/video: WebRTC.
-   Push: Firebase Cloud Messaging.
-   Deployment: Containerized and independently deployable.
-   Design: Premium, mobile-first QaribuTech visual system.

Do not change these decisions without a documented technical reason and
explicit approval.

### PRODUCT SCOPE

Implement all modules defined in this specification:

-   Authentication and identity.
-   Private messaging.
-   Groups.
-   Communities and chatrooms.
-   Voice and video calls.
-   Social profiles and discovery.
-   Media and attachments.
-   Music and DJ community extension.
-   Notifications.
-   Administration and moderation.

Preserve the detailed requirements in each corresponding section of this
specification.

### DESIGN SYSTEM --- STRICT REQUIREMENTS

Use the QaribuTech visual direction and exact supplied design tokens.

Light theme: - Primary burgundy: `#72283F` - Dark burgundy: `#521A2C` -
Coral: `#E77B75` - Background: `#F8F6F1` - Surface: `#FFFFFF` - Primary
text: `#29252A` - Secondary text: `#85818A` - Mint accent: `#A9DCCB` -
Border: `#EAE5E0`

Dark theme: - Background: `#08090D` - Surface: `#15161C` - Elevated
surface: `#20212A` - Primary: `#A94A67` - Coral: `#E77B75` - Primary
text: `#FFFFFF` - Secondary text: `#AAA6B0`

Use Manrope or Plus Jakarta Sans.

Build a reusable Compose design system with: - Typography tokens. -
Color tokens. - Spacing tokens. - Radius tokens. - Elevation tokens. -
Component states. - Motion definitions.

Implement light, dark, system, and AMOLED themes, with persistent
settings and optional accent palettes.

Use selective glassmorphism, restrained shadows, controlled blur, and
consistent rounded surfaces.

Avoid excessive gradients, neon glows, decorative elements, oversized
controls, generic templates, and copied competitor interfaces.

Create reusable components for conversation cards, message bubbles,
avatars, status indicators, floating navigation, bottom sheets, dialogs,
contextual menus, reactions, attachment previews, voice waveforms, call
controls, search fields, loading skeletons, empty states, error states,
and offline banners.

Minimum interactive touch target: 48dp.

### NAVIGATION AND SCREENS

Implement: - Splash. - Onboarding. - Authentication. - OTP
verification. - Profile setup. - Chats. - Conversations. - Conversation
details. - Group chats and group details. - Communities. - Chatrooms. -
Discovery. - Profiles. - Calls and call history. - Notifications. -
Search. - Media gallery and attachment viewer. - Settings. - Privacy
settings. - Security settings. - Device management. - Blocked users. -
Account management. - Legal and about information.

Primary navigation: Chats, Communities, Discover, Profile.

### ANIMATION

Use Jetpack Compose Animation, AnimatedContent, AnimatedVisibility,
shared transitions where appropriate, spring-based motion, Lottie, and
Rive where justified.

Implement branded launch transitions, onboarding, message appearance,
reactions, contextual menus, voice waveforms, recording indicators,
profile expansion, navigation, call connection, loading, and
offline/reconnection states.

Respect reduced-motion preferences.

Use GSAP only for a future web client or marketing website, not inside
native Android UI.

### ANDROID ARCHITECTURE

Use Kotlin, Jetpack Compose, Material 3, Hilt, Coroutines, StateFlow,
Room, DataStore, Ktor Client or Retrofit, Kotlin Serialization,
Navigation Compose, Coil, WorkManager, and Android Keystore.

Use modular Clean Architecture with: - `core:common` -
`core:designsystem` - `core:navigation` - `core:network` -
`core:database` - `core:security` - `core:encryption` - `core:media` -
`core:testing`

Feature modules: - `feature:onboarding` - `feature:authentication` -
`feature:home` - `feature:conversations` - `feature:messaging` -
`feature:groups` - `feature:communities` - `feature:chatrooms` -
`feature:profiles` - `feature:discovery` - `feature:calls` -
`feature:notifications` - `feature:settings` - `feature:administration`

Use ViewModels, repository interfaces, lifecycle-aware state, and
separate domain models, database entities, and API DTOs.

### BACKEND

Use Kotlin/Ktor as the selected backend default.

Build a modular monolith with: - Identity. - Users. - Devices. -
Sessions. - Messaging. - Conversations. - Groups. - Communities. -
Chatrooms. - Presence. - Media. - Calls. - Notifications. -
Moderation. - Administration. - Analytics.

Use PostgreSQL, Redis, REST, WebSockets, S3-compatible storage,
background workers, Docker, and OpenTelemetry-compatible
instrumentation.

Define stable API contracts and explicit module boundaries.

### HYBRID DEPLOYMENT

Provide cloud and self-hosted deployment profiles using the same API
contracts.

Cloud profile: - Managed application hosting. - Managed PostgreSQL. -
Managed object storage. - Managed cache where appropriate. - FCM. -
Monitoring and backups.

Self-hosted profile: - Docker Compose. - PostgreSQL. - Redis. -
S3-compatible storage. - API backend. - WebSocket gateway. - Background
workers. - Reverse proxy. - TURN infrastructure. - Monitoring and
backups.

Provide `.env.example`, migrations, health checks, deployment scripts,
backup and restore instructions, and production deployment
documentation.

Never commit real secrets or hardcode infrastructure URLs and
credentials in the Android application.

### END-TO-END ENCRYPTION

Use an established and independently reviewed Signal Protocol
implementation or maintained compatible library.

Do not invent cryptographic algorithms.

Implement identity keys, signed prekeys, one-time prekeys, session
establishment, Double Ratchet, per-device sessions, established group
encryption, device verification, key rotation, authenticated device
linking, secure local key storage, forward secrecy, and post-compromise
security.

Encrypt private messages before they leave the sender's device.

Encrypt media locally before upload.

The backend must relay encrypted envelopes without access to private
message plaintext.

Keep private keys out of ordinary database fields.

Document cryptographic assumptions and verify Android compatibility,
maintenance status, and licensing of the selected libraries.

Do not claim E2EE works until independent-device interoperability tests
pass.

### DATABASE

Create versioned PostgreSQL migrations for:

`users`, `user_profiles`, `user_settings`, `devices`, `sessions`,
`identity_keys`, `prekeys`, `conversations`, `conversation_members`,
`messages`, `message_attachments`, `message_receipts`,
`message_reactions`, `message_edits`, `groups`, `group_members`,
`communities`, `chatrooms`, `room_members`, `room_roles`,
`room_invites`, `calls`, `call_participants`, `notifications`,
`reports`, `moderation_actions`, `blocked_users`, `dj_requests`,
`playback_sessions`, and `audit_events`.

Use UUID identifiers, foreign keys, unique constraints, indexes,
transactional writes, pagination, idempotency keys, retention policies,
and migrations.

Do not store private conversation plaintext in server-side message
records.

### REALTIME MESSAGING

Use authenticated WebSockets.

Implement message submission, acknowledgements, delivery, read events,
typing, presence, group events, conversation updates, and call
signaling.

Use event identifiers, deduplication, ordering rules, reconnect
handling, exponential backoff, and a transactional outbox.

A WebSocket send is not proof of delivery.

### OFFLINE-FIRST

Use Room for persistent local data.

Implement cached messages and conversations, drafts, pending message
queues, retries, upload/download queues, synchronization cursors,
reconnect handling, event reconciliation, and background
synchronization.

Message states: - Pending. - Sending. - Sent. - Delivered. - Read. -
Failed.

Maintain correct state after process termination and device restart.

### MEDIA

Implement secure uploads and downloads, image compression, video
processing, thumbnails, resumable transfers, validation, MIME checks,
attachment authorization, and storage quotas.

Encrypt E2EE media before upload.

Never expose attachment keys in logs, public URLs, or notification
payloads.

### WEBRTC

Implement actual voice and video communication, including signaling,
session negotiation, ICE handling, STUN/TURN, call lifecycle,
reconnection, group calls, incoming-call notifications, audio routing,
and camera management.

Do not create fake call screens.

### SECURITY

Implement TLS, secure authentication, short-lived access tokens,
refresh-token rotation, Android Keystore, backend authorization, rate
limiting, abuse protection, input validation, secure uploads, audit
trails, account deletion, data export, privacy controls, blocking, and
reporting.

Never log passwords, tokens, private keys, message plaintext, or
sensitive attachment keys.

### ADMINISTRATION

Implement user management, reports, moderation, suspensions, appeals,
role-based access, operational monitoring, service health, analytics,
and audit history.

Private E2EE message content must remain inaccessible to platform
administrators.

### TESTING

Create unit, integration, security, and UI tests.

Test authentication, navigation, ViewModels, repositories, database
behavior, offline queues, encryption, message state, media, settings,
API contracts, authorization, WebSocket delivery, event deduplication,
membership permissions, and rate limits.

Security tests must cover cross-device encryption, replay resistance,
unauthorized device access, key rotation, group membership changes,
token expiration, session revocation, access-control bypass, and
sensitive logging.

Clearly distinguish mock tests from real end-to-end verification.

### PRODUCTION QUALITY

Do not leave: - Dead buttons. - Placeholder routes. - Fake message
delivery. - Fake encryption. - Hardcoded user identities. - Hardcoded
production credentials. - Unimplemented navigation. - Mock-only
integrations presented as real. - Unhandled loading, error, or offline
states.

Implement loading, empty, success, error, and offline states.

Ensure accessibility and adaptive Android layouts.

### IMPLEMENTATION PHASES

Phase 1: Repository foundation, Gradle, design system, navigation,
themes, splash, onboarding, authentication UI.

Phase 2: Identity backend, profiles, devices, sessions.

Phase 3: Cryptographic foundation, key registration, device identity,
encrypted sessions.

Phase 4: Conversations, realtime messaging, receipts, reactions,
replies, local persistence, offline synchronization.

Phase 5: Groups, membership, roles, group encryption.

Phase 6: Media and encrypted attachments.

Phase 7: Communities, chatrooms, discovery, moderation.

Phase 8: Presence, push notifications, voice notes.

Phase 9: WebRTC voice and video.

Phase 10: Music/DJ extension, analytics, administration.

Phase 11: Cloud deployment, self-hosted deployment, performance testing,
security audits, and release preparation.

### GOOGLE AI STUDIO EXECUTION RULES

Before writing code:

1.  Analyze this complete specification.
2.  Establish repository architecture.
3.  Identify dependencies.
4.  Verify cryptographic and WebRTC library compatibility.
5.  Define API contracts.
6.  Define database migrations.
7.  Establish design tokens.
8.  Establish module dependency rules.
9.  Produce an implementation plan.
10. Identify technical risks.

Then implement the project in controlled phases.

If the environment cannot directly compile or preview native Kotlin
Android projects, do not replace the application with React or a web
prototype. Generate the actual Android source, Gradle files, backend
source, and deployment artifacts in a clearly structured project.

For unavailable dependencies, explain the issue and provide a viable
documented alternative.

Use real integrations when credentials and infrastructure are available.
For services requiring user-provided credentials, create documented
environment configuration and setup instructions.

Do not claim external services have been connected or tested when they
have not.

Maintain a feature implementation matrix with these states:

-   Not started.
-   In progress.
-   Implemented.
-   Tested.
-   Verified in production-like environment.

Never mark a feature complete solely because its UI has been generated.

### DELIVERABLES

Produce:

1.  Complete Android source code.
2.  Complete backend source code.
3.  Gradle project configuration.
4.  PostgreSQL schema and migrations.
5.  API documentation.
6.  WebSocket event documentation.
7.  Encryption architecture documentation.
8.  Docker deployment.
9.  Cloud deployment profile.
10. Self-hosted deployment profile.
11. Environment templates.
12. Automated tests.
13. Security documentation.
14. Architecture diagrams.
15. Setup instructions.
16. Development instructions.
17. Production deployment instructions.
18. Troubleshooting documentation.
19. Release build instructions.
20. APK generation instructions.

### FINAL ACCEPTANCE GATE

Do not mark the application production-ready until:

-   Android build succeeds.
-   Backend build succeeds.
-   Database migrations succeed.
-   Authentication works.
-   Realtime messaging works.
-   E2EE is verified between independent devices.
-   Encrypted media transfer works.
-   Group permissions work.
-   Offline synchronization works.
-   Push notifications work.
-   Voice/video calling works.
-   Self-hosted deployment works.
-   Cloud deployment configuration works.
-   Automated tests pass.
-   Security testing is completed.
-   No critical unresolved vulnerabilities remain.

### FINAL DIRECTIVE

Build QaribuTech Chat as a premium, reliable, secure, and scalable
communication ecosystem.

Prioritize excellent native Android experience, real E2EE, reliable
realtime delivery, modular hybrid infrastructure, beautiful design,
offline-first operation, real voice/video communication,
production-grade security, maintainability, and future expansion.

Preserve all established product decisions.

Do not simplify the product into a basic chat clone.

Do not sacrifice architecture for visual appearance or visual quality
for technical convenience.

Build in verified phases with working functionality, real integrations,
automated tests, and complete documentation.

------------------------------------------------------------------------

# Part VII --- Final Project Notes

## 29. Product naming

The final app name is intentionally undecided. Keep the application
identity configurable. Do not block technical implementation on naming.

## 30. Recommended first milestone

Build a beautiful, working native Android application with:

-   Authentication.
-   Profiles.
-   Encrypted one-to-one messaging.
-   Encrypted media sharing.
-   Delivery/read receipts.
-   Offline synchronization.
-   Light, dark, and AMOLED themes.

Then expand into groups, communities, presence, calls, and advanced
features without changing the established architecture.

## 31. Important implementation distinction

Google AI Studio can assist with source generation and implementation,
but a native APK must ultimately be compiled and verified through the
Android Gradle toolchain. A generated preview is not proof of a working
native application.

The architecture, design system, and QaribuTech product identity are
established. The app name can be chosen later.
