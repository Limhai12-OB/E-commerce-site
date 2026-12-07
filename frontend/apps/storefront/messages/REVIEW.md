# Khmer Text Review

**Status: pending linguistic review.** Every Khmer string in `km.json` was drafted during Task 13 by the
development team, not by a qualified Khmer reviewer. None of it may reach customers before a native Khmer
speaker has reviewed and approved it (NFR-LOC-003; PD-005 Section 3.3).

| Key | Khmer (draft) | English source | Review notes |
|---|---|---|---|
| `Metadata.title` | ហាង (កំណែអភិវឌ្ឍន៍) | Store (development) | Placeholder until the business name is confirmed (UBD-37) |
| `Metadata.description` | កំណែអភិវឌ្ឍន៍នៃហាងសម្រាប់អតិថិជន។ មិនទាន់ទទួលការបញ្ជាទិញទេ។ | Development build of the customer storefront. Not open for orders. | |
| `Header.skipToContent` | រំលងទៅមាតិកាចម្បង | Skip to main content | Read by screen readers |
| `Header.identity` | ឈ្មោះហាងនឹងបញ្ជាក់ពេលក្រោយ | Store name to be confirmed | Placeholder (UBD-37) |
| `Header.developmentBadge` | កំណែអភិវឌ្ឍន៍ | Development | |
| `LanguageSwitcher.label` | ភាសា | Language | |
| `LanguageSwitcher.current` | (ភាសាបច្ចុប្បន្ន) | (current language) | Read by screen readers |
| `Footer.label` | ព័ត៌មានគេហទំព័រ | Site information | |
| `Footer.pending` | ព័ត៌មានអាជីវកម្ម ទំព័រជំនួយ និងគោលការណ៍ នឹងបង្ហាញនៅទីនេះ បន្ទាប់ពីត្រូវបានកំណត់រួច។ | Business details, help pages, and policies appear here once they are configured. | |
| `Footer.development` | កំណែអភិវឌ្ឍន៍។ ហាងនេះមិនទទួលការបញ្ជាទិញទេ។ | Development build. This storefront does not accept orders. | |
| `Home.title` | មូលដ្ឋានគ្រឹះនៃហាង | Storefront foundation | |
| `Home.intro` | កាតាឡុក រទេះទំនិញ និងការទូទាត់ប្រាក់ ... | The catalog, cart, and checkout are built in later milestones. ... | Check terms for "cart" and "checkout" against the glossary to be agreed |
| `Home.typographyTitle` | គំរូអក្សរខ្មែរ | Khmer typography sample | |
| `Home.typographyHint` | ជើងអក្សរ និងស្រៈ មិនត្រូវកាត់ចេញ ឬជាន់គ្នារវាងបន្ទាត់ទេ។ | Stacked consonants and vowel signs must not be clipped or overlap between lines. | |
| `Home.typographySample` | ព្រះរាជាណាចក្រកម្ពុជា។ ស្ត្រី ក្សត្រ ... | (same Khmer text in both locales) | Rendering test text with subscript consonants; shown with `lang="km"` |
| `Home.statusTitle` | ការតភ្ជាប់ទៅម៉ាស៊ីនមេ | Backend connection | Developer-facing |
| `Home.statusReady` | បានតភ្ជាប់។ ម៉ាស៊ីនមេរាយការណ៍ថារួចរាល់។ | Connected. The backend reports that it is ready. | Developer-facing |
| `Home.statusUnavailable` | មិនទាន់តភ្ជាប់។ សូមចាប់ផ្តើមមូលដ្ឋានទិន្នន័យ និងម៉ាស៊ីនមេ ... | Not connected. Start the database and the backend, then reload this page. | Developer-facing |
| `Loading.label` | កំពុងផ្ទុក | Loading | |
| `Error.title` | មានបញ្ហាកើតឡើង | Something went wrong | |
| `Error.body` | មិនអាចបង្ហាញទំព័រនេះបានទេ។ សូមព្យាយាមម្តងទៀត។ | This page could not be shown. Please try again. | |
| `Error.retry` | ព្យាយាមម្តងទៀត | Try again | |
| `Error.reference` | លេខយោង៖ {digest} | Reference: {digest} | `{digest}` is a placeholder; keep it unchanged |
| `NotFound.title` | រកមិនឃើញទំព័រ | Page not found | |
| `NotFound.body` | អាសយដ្ឋានអាចវាយខុស ឬទំព័រអាចត្រូវបានផ្លាស់ទី។ | The address may be mistyped, or the page may have moved. | |
| `NotFound.home` | ទៅទំព័រដើម | Go to the home page | |

The application-level error page (`src/app/global-error.tsx`) and the root not-found page (`src/app/not-found.tsx`)
render outside the message provider and contain the same Khmer strings for `Error.*` and `NotFound.*` inline; review
them together with this table.
