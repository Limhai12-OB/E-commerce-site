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

### Task 14 additions (account pages)

Drafted during Task 14 by the development team; pending review like the rows above. Terms used consistently: គណនី (account), ចូលគណនី (sign in), ចាកចេញ (sign out), ពាក្យសម្ងាត់ (password), វគ្គ (session), តំណ (link).

| Key | Khmer (draft) | English source | Review notes |
|---|---|---|---|
| `Header.account` | គណនីរបស់ខ្ញុំ | My account | Task 14 draft |
| `Header.signIn` | ចូលគណនី | Sign in | Task 14 draft |
| `Header.accountMenu` | គណនី | Account | Task 14 draft |
| `Auth.email` | អាសយដ្ឋានអ៊ីមែល | Email address | Task 14 draft |
| `Auth.password` | ពាក្យសម្ងាត់ | Password | Task 14 draft; check the term for "password" (ពាក្យសម្ងាត់) against the glossary to be agreed |
| `Auth.newPassword` | ពាក្យសម្ងាត់ថ្មី | New password | Task 14 draft |
| `Auth.confirmPassword` | វាយពាក្យសម្ងាត់ថ្មីម្តងទៀត | Repeat the new password | Task 14 draft |
| `Auth.currentPassword` | ពាក្យសម្ងាត់បច្ចុប្បន្ន | Current password | Task 14 draft |
| `Auth.fullName` | ឈ្មោះពេញ | Full name | Task 14 draft |
| `Auth.phone` | លេខទូរស័ព្ទ (មិនបង្ខំ) | Phone number (optional) | Task 14 draft |
| `Auth.phoneHint` | លេខទូរស័ព្ទកម្ពុជា ឧទាហរណ៍ 012 345 678។ | A Cambodian number, for example 012 345 678. | Task 14 draft |
| `Auth.showPassword` | បង្ហាញពាក្យសម្ងាត់ | Show password | Task 14 draft |
| `Auth.hidePassword` | លាក់ពាក្យសម្ងាត់ | Hide password | Task 14 draft |
| `Auth.passwordHint` | យ៉ាងតិច ១៥ តួអក្សរ។ ប្រយោគខ្លីមួយដែលអ្នកចាំបាន គឺល្អណាស់។ អាចប្រើដកឃ្លា និងតួអក្សរគ្រប់ប្រភេទ។ | At least 15 characters. A short sentence you can remember works well; spaces and any characters are allowed. | Task 14 draft; check the term for "password" (ពាក្យសម្ងាត់) against the glossary to be agreed |
| `Auth.required` | ត្រូវតែបំពេញ | Required | Task 14 draft |
| `SignIn.title` | ចូលគណនី | Sign in | Task 14 draft |
| `SignIn.intro` | ចូលគណនី ដើម្បីមើលព័ត៌មានគណនីរបស់អ្នក។ | Sign in to see your account. | Task 14 draft |
| `SignIn.submit` | ចូលគណនី | Sign in | Task 14 draft |
| `SignIn.submitting` | កំពុងចូលគណនី | Signing in | Task 14 draft |
| `SignIn.forgot` | ភ្លេចពាក្យសម្ងាត់? | Forgot your password? | Task 14 draft |
| `SignIn.noAccount` | មិនទាន់មានគណនី? | New here? | Task 14 draft |
| `SignIn.register` | បង្កើតគណនី | Create an account | Task 14 draft |
| `SignIn.expired` | វគ្គរបស់អ្នកបានបញ្ចប់។ សូមចូលគណនីម្តងទៀត។ | Your session has ended. Please sign in again. | Task 14 draft |
| `SignIn.signedOut` | អ្នកបានចាកចេញពីគណនីហើយ។ | You have signed out. | Task 14 draft |
| `SignIn.passwordChanged` | ពាក្យសម្ងាត់របស់អ្នកត្រូវបានប្តូរ។ សូមចូលគណនីដោយប្រើពាក្យសម្ងាត់ថ្មី។ | Your password was changed. Sign in with the new password. | Task 14 draft |
| `Register.title` | បង្កើតគណនី | Create an account | Task 14 draft |
| `Register.intro` | គណនីអនុញ្ញាតឱ្យអ្នកមើលព័ត៌មានរបស់អ្នក ហើយនៅពេលបើកការបញ្ជាទិញ អ្នកអាចមើលការបញ្ជាទិញរបស់អ្នកផងដែរ។ | An account lets you see your details and, once ordering opens, your orders. | Task 14 draft |
| `Register.submit` | បង្កើតគណនី | Create account | Task 14 draft |
| `Register.submitting` | កំពុងបង្កើតគណនី | Creating account | Task 14 draft |
| `Register.haveAccount` | មានគណនីរួចហើយ? | Already have an account? | Task 14 draft |
| `Register.doneTitle` | សូមអរគុណ | Thank you | Task 14 draft |
| `Register.done` | ប្រសិនបើអាសយដ្ឋាននេះមិនធ្លាប់បានចុះឈ្មោះ គណនីរបស់អ្នករួចរាល់ ហើយអ្នកអាចចូលគណនីបានឥឡូវនេះ។ ប្រសិនបើធ្លាប់ចុះឈ្មោះហើយ យើងបានផ្ញើសារទៅអាសយដ្ឋាននោះជំនួសវិញ។ | If this address was not registered before, your account is ready and you can sign in now. If it was, we sent a message to that address instead. | Task 14 draft |
| `Register.toSignIn` | ទៅចូលគណនី | Go to sign in | Task 14 draft |
| `Recovery.title` | កំណត់ពាក្យសម្ងាត់ឡើងវិញ | Reset your password | Task 14 draft |
| `Recovery.intro` | សូមបញ្ចូលអាសយដ្ឋានអ៊ីមែលនៃគណនីរបស់អ្នក។ យើងនឹងផ្ញើតំណមួយ ដើម្បីជ្រើសរើសពាក្យសម្ងាត់ថ្មី។ | Enter the email address of your account. We will send a link to choose a new password. | Task 14 draft |
| `Recovery.submit` | ផ្ញើតំណ | Send link | Task 14 draft |
| `Recovery.submitting` | កំពុងផ្ញើ | Sending | Task 14 draft |
| `Recovery.sentTitle` | សូមពិនិត្យអ៊ីមែលរបស់អ្នក | Check your email | Task 14 draft |
| `Recovery.sent` | ប្រសិនបើមានគណនីសម្រាប់អាសយដ្ឋាននេះ យើងបានផ្ញើតំណទៅកាន់វា។ តំណនេះប្រើបានតែម្តង និងក្នុងរយៈពេល ៣០ នាទី។ | If an account exists for this address, we sent a link to it. The link works once and for 30 minutes. | Task 14 draft |
| `Recovery.unavailable` | ការកំណត់ពាក្យសម្ងាត់ឡើងវិញតាមអ៊ីមែល មិនទាន់អាចប្រើបាននៅឡើយទេ។ សូមព្យាយាមម្តងទៀតនៅពេលក្រោយ។ | Password reset by email is not available yet. Please try again later. | Task 14 draft |
| `Recovery.chooseTitle` | ជ្រើសរើសពាក្យសម្ងាត់ថ្មី | Choose a new password | Task 14 draft |
| `Recovery.chooseIntro` | ពាក្យសម្ងាត់ថ្មីនឹងជំនួសពាក្យសម្ងាត់ចាស់ ហើយចាកចេញពីគណនីរបស់អ្នកនៅគ្រប់ទីកន្លែង។ | Your new password replaces the old one and signs you out everywhere. | Task 14 draft |
| `Recovery.chooseSubmit` | រក្សាទុកពាក្យសម្ងាត់ថ្មី | Save new password | Task 14 draft |
| `Recovery.chooseSubmitting` | កំពុងរក្សាទុក | Saving | Task 14 draft |
| `Recovery.invalidLink` | តំណនេះលែងប្រើបានហើយ។ វាប្រហែលជាត្រូវបានប្រើរួច ឬផុតកំណត់។ សូមស្នើសុំតំណថ្មីខាងក្រោម។ | This link is not valid any more. It may have been used already or have expired. Request a new one below. | Task 14 draft |
| `Recovery.mismatch` | ពាក្យសម្ងាត់ទាំងពីរមិនដូចគ្នាទេ។ | The two passwords are not the same. | Task 14 draft |
| `Recovery.doneTitle` | ពាក្យសម្ងាត់ត្រូវបានប្តូរ | Password changed | Task 14 draft |
| `Recovery.done` | ពាក្យសម្ងាត់របស់អ្នកត្រូវបានប្តូរ ហើយអ្នកត្រូវបានចាកចេញពីគណនីនៅលើឧបករណ៍ទាំងអស់។ | Your password was changed and you were signed out on every device. | Task 14 draft |
| `Recovery.requestNew` | ស្នើសុំតំណថ្មី | Request a new link | Task 14 draft |
| `Account.title` | គណនីរបស់ខ្ញុំ | My account | Task 14 draft |
| `Account.details` | ព័ត៌មានរបស់អ្នក | Your details | Task 14 draft |
| `Account.memberSince` | សមាជិកតាំងពី {date} | Member since {date} | Task 14 draft |
| `Account.language` | ភាសាសម្រាប់សារ | Language for messages | Task 14 draft |
| `Account.languageKm` | ខ្មែរ | ខ្មែរ (Khmer) | Task 14 draft; language names follow CMP-08 (own script first) |
| `Account.languageEn` | English (អង់គ្លេស) | English | Task 14 draft; language names follow CMP-08 (own script first) |
| `Account.edit` | កែព័ត៌មាន | Edit details | Task 14 draft |
| `Account.save` | រក្សាទុកព័ត៌មាន | Save details | Task 14 draft |
| `Account.saving` | កំពុងរក្សាទុក | Saving | Task 14 draft |
| `Account.cancel` | បោះបង់ | Cancel | Task 14 draft |
| `Account.saved` | ព័ត៌មានរបស់អ្នកត្រូវបានរក្សាទុក។ | Your details were saved. | Task 14 draft |
| `Account.changed` | ព័ត៌មានរបស់អ្នកត្រូវបានកែនៅក្នុងផ្ទាំងផ្សេង។ កំណែចុងក្រោយកំពុងបង្ហាញ។ សូមធ្វើការកែប្រែរបស់អ្នកម្តងទៀត។ | Your details were changed in another window. The latest version is shown; please make your change again. | Task 14 draft |
| `Account.passwordTitle` | ប្តូរពាក្យសម្ងាត់ | Change password | Task 14 draft |
| `Account.passwordSubmit` | ប្តូរពាក្យសម្ងាត់ | Change password | Task 14 draft |
| `Account.passwordSubmitting` | កំពុងប្តូរពាក្យសម្ងាត់ | Changing password | Task 14 draft |
| `Account.passwordDone` | ពាក្យសម្ងាត់របស់អ្នកត្រូវបានប្តូរ។ ឧបករណ៍ផ្សេងទៀតត្រូវបានចាកចេញពីគណនី។ | Your password was changed. Other devices were signed out. | Task 14 draft |
| `Account.signOut` | ចាកចេញ | Sign out | Task 14 draft |
| `Account.signingOut` | កំពុងចាកចេញ | Signing out | Task 14 draft |
| `Account.later` | ការបញ្ជាទិញ និងអាសយដ្ឋានដែលបានរក្សាទុករបស់អ្នក នឹងបង្ហាញនៅទីនេះ នៅពេលបើកការបញ្ជាទិញ។ | Your orders and saved addresses will appear here once ordering opens. | Task 14 draft |
| `Account.phoneNone` | គ្មានលេខទូរស័ព្ទ | No phone number | Task 14 draft |
| `Errors.notVerified` | អាសយដ្ឋានអ៊ីមែល ឬពាក្យសម្ងាត់ មិនត្រឹមត្រូវទេ។ | The email address or password is not correct. | Task 14 draft; error message mapped from a stable backend code |
| `Errors.rateLimited` | ព្យាយាមច្រើនដងពេក។ សូមរង់ចាំ {seconds} វិនាទី រួចព្យាយាមម្តងទៀត។ | Too many attempts. Please wait {seconds} seconds and try again. | Task 14 draft; error message mapped from a stable backend code |
| `Errors.rateLimitedShort` | ព្យាយាមច្រើនដងពេក។ សូមរង់ចាំបន្តិច រួចព្យាយាមម្តងទៀត។ | Too many attempts. Please wait a moment and try again. | Task 14 draft; error message mapped from a stable backend code |
| `Errors.network` | មិនអាចភ្ជាប់ទៅហាងបានទេ។ សូមពិនិត្យការតភ្ជាប់របស់អ្នក ហើយព្យាយាមម្តងទៀត។ | We could not reach the store. Check your connection and try again. | Task 14 draft; error message mapped from a stable backend code |
| `Errors.sessionExpired` | វគ្គរបស់អ្នកបានបញ្ចប់។ សូមចូលគណនីម្តងទៀត។ | Your session has ended. Please sign in again. | Task 14 draft; error message mapped from a stable backend code |
| `Errors.generic` | មានបញ្ហាកើតឡើង។ សូមព្យាយាមម្តងទៀត។ | Something went wrong. Please try again. | Task 14 draft; error message mapped from a stable backend code |
| `Errors.reference` | លេខយោង៖ {id} | Reference: {id} | Task 14 draft; error message mapped from a stable backend code |
| `Errors.fixFields` | សូមកែប្រអប់ដែលបានសម្គាល់។ | Please correct the highlighted fields. | Task 14 draft; error message mapped from a stable backend code |
| `Fields.NOT_BLANK` | ប្រអប់នេះត្រូវតែបំពេញ។ | This field is required. | Task 14 draft; error message mapped from a stable backend code |
| `Fields.NOT_NULL` | ប្រអប់នេះត្រូវតែបំពេញ។ | This field is required. | Task 14 draft; error message mapped from a stable backend code |
| `Fields.EMAIL` | សូមបញ្ចូលអាសយដ្ឋានអ៊ីមែលដែលត្រឹមត្រូវ។ | Enter a valid email address. | Task 14 draft; error message mapped from a stable backend code |
| `Fields.SIZE` | អត្ថបទនេះវែងពេក។ | This is too long. | Task 14 draft; error message mapped from a stable backend code |
| `Fields.PATTERN` | តម្លៃនេះមិនត្រូវបានទទួលយកទេ។ | This value is not accepted. | Task 14 draft; error message mapped from a stable backend code |
| `Fields.INVALID` | តម្លៃនេះមិនត្រូវបានទទួលយកទេ។ | This value is not accepted. | Task 14 draft; error message mapped from a stable backend code |
| `Fields.INVALID_TYPE` | តម្លៃនេះមិនត្រូវបានទទួលយកទេ។ | This value is not accepted. | Task 14 draft; error message mapped from a stable backend code |
| `Fields.PHONE_INVALID` | សូមបញ្ចូលលេខទូរស័ព្ទកម្ពុជា ឧទាហរណ៍ 012 345 678។ | Enter a Cambodian phone number, for example 012 345 678. | Task 14 draft; error message mapped from a stable backend code |
| `Fields.PASSWORD_TOO_SHORT` | សូមប្រើយ៉ាងតិច ១៥ តួអក្សរ។ | Use at least 15 characters. | Task 14 draft; error message mapped from a stable backend code |
| `Fields.PASSWORD_TOO_LONG` | សូមប្រើយ៉ាងច្រើន ២៥៦ តួអក្សរ។ | Use at most 256 characters. | Task 14 draft; error message mapped from a stable backend code |
| `Fields.PASSWORD_TOO_COMMON` | ពាក្យសម្ងាត់នេះសាមញ្ញពេក ឬងាយទាយ។ សូមសាកល្បងប្រើប្រយោគខ្លីមួយជំនួសវិញ។ | This password is too common or easy to guess. Try a short sentence instead. | Task 14 draft; check the term for "password" (ពាក្យសម្ងាត់) against the glossary to be agreed |
| `Fields.PASSWORD_CONTAINS_ACCOUNT_DETAILS` | កុំប្រើឈ្មោះ ឬអាសយដ្ឋានអ៊ីមែលរបស់អ្នកនៅក្នុងពាក្យសម្ងាត់។ | Do not use your name or email address in the password. | Task 14 draft; error message mapped from a stable backend code |
| `Fields.PASSWORD_UNCHANGED` | សូមជ្រើសរើសពាក្យសម្ងាត់ដែលខុសពីពាក្យសម្ងាត់បច្ចុប្បន្ន។ | Choose a password different from the current one. | Task 14 draft; error message mapped from a stable backend code |
| `Fields.NOT_EDITABLE` | មិនអាចប្តូរនៅទីនេះបានទេ។ | This cannot be changed here. | Task 14 draft; error message mapped from a stable backend code |

The application-level error page (`src/app/global-error.tsx`) and the root not-found page (`src/app/not-found.tsx`)
render outside the message provider and contain the same Khmer strings for `Error.*` and `NotFound.*` inline; review
them together with this table.
