---
trigger: always_on
---

# General Abstract Solution Ideas Summary

## 1. Feature Development and Component Design

1. When adding new general selection components, follow the project's unified design specifications to ensure consistency in component style and interaction, reducing the cost of visual and operational cognition.
2. Encapsulate general hooks for data aggregation, extract calculation logic of different dimensions into pure functions, realize decoupling of logic and views, and improve code reusability and testability.
3. When refactoring existing components, extend functions by adding slots/attributes to avoid modifying the original core logic and reduce regression risks; adjust the order of internal elements of components according to prototype layout to ensure the interaction experience matches the design expectations.
4. In feature iteration, only modify the presentation layer copy/identification and keep the underlying core business logic unchanged to achieve rapid demand adaptation without affecting original functions.
5. When optimizing data visualization display, sort data by time dimension to ensure logical coherence of data display; configure fallback test data to ensure that visualization components can render normally even without real data.
6. When developing dynamic content display functions, make conditional branch judgments based on business rules and realize multi-language adaptation with international configuration to ensure the universality of the product.

## 2. Configuration Management and Environment Adaptation

1. Centralized configuration management: Create a unified configuration file, split configuration objects by business/service dimension, and centrally manage all hard-coded configuration items; business code references parameters by importing configuration objects to avoid hard coding scattered everywhere and improve maintenance efficiency.
2. Sensitive information management: Store sensitive configurations (such as API keys) through environment variable files and realize parameter injection by using the framework's automatic loading mechanism; adjust the version control strategy of environment variable files according to the build/deployment process to balance security and build availability.
3. Full project configuration combing: Comb all configuration items through global retrieval and uniformly incorporate them into the centralized configuration + environment variable system to avoid functional abnormalities caused by missing configurations.

## 3. Dependence and Build Problem Solving

1. Abandoned dependency processing: Reject temporary hot-fix solutions and adopt a complete replacement method, select official/mainstream compatible dependencies of the framework to replace abandoned dependencies; adapt the API of new dependencies and refactor project code to ensure that original business functions are not affected and solve build problems from the root.
2. Build verification: After dependency/configuration modification, execute the project build command and verify the repair effect through the actual build results to ensure that the problem is completely solved.

## 4. Third-Party API Integration

1. Interface adaptation: Sort out the request parameters and response structure of third-party interfaces, define strong type constraints to ensure the accuracy of parameter transmission and data parsing, and reduce type errors.
2. Logic refactoring: Remove the original mock data logic, encapsulate general API request methods, initiate real requests with business required parameters, and realize seamless switching from mock to real interfaces.
3. Interface authentication troubleshooting: Check the spelling and format of keys, addresses and other information in the configuration file to ensure that the authentication information is correct and avoid interface request failures caused by configuration errors.
4. Frontend rendering adaptation: Refactor frontend display components according to the response structure of real interfaces to realize correct binding of data and views; supplement international copy synchronously to ensure the integrity of display content.

## 5. Data Storage and Interactive Component Debugging

1. Multi-data entry storage optimization: Adjust the data storage logic to support batch storage and reading of array types, compatible with the business requirements of multiple data entries in a single scenario; optimize the data aggregation logic, calculate by business dimension grouping to ensure the accuracy of data statistics.
2. Interactive component state synchronization problems:
   - Cross-thread state synchronization: Replace trigger-based events with listener-based event processing to capture component state changes in real time; realize state transmission between different threads through the bridging method provided by the framework to ensure no loss of state synchronization.
   - State feedback loop: Record the state operations actively triggered by the component through reference variables, filter out repeated state updates triggered by itself, and avoid component freezes and jumps caused by circular triggering.
   - Completeness of operation response: Supplement event processing for different operation scenarios (such as fast dragging, slow dragging) to ensure that all user operations can trigger correct state updates and improve the stability of component interaction.
   - First-hydration measurement ownership: For charts, pill selectors, pagers, or any widget that depends on `onLayout`, define a stable first-render fallback using a screen-level or shell-level contract instead of a tiny placeholder size. Then verify the widget again when hydrated data arrives after mount, especially on the first post-login route entry.
   - Nested scroll ownership: When a wheel picker, inner list, or dialog scroller sits inside a parent `ScrollView`, keep `nestedScrollEnabled` on both containers but also coordinate gesture ownership explicitly. Let the child notify the parent when interaction starts, temporarily disable parent scrolling during the drag, and restore it on release so the outer panel does not steal the gesture on native devices.
   - Transient async state ownership: Distinguish scanning/importing/saving/submitting flags by action scope, and verify they return to idle on success, failure, cancel, and route re-entry. Do not let one async branch drive an unrelated CTA spinner.
3. Debounce processing: Add debounce logic to components with high-frequency state updates to reduce unnecessary re-rendering, improve component operation performance, and only record the final valid operation results.

## 6. Internationalization Adaptation

1. Refactoring of non-internationalized pages: Sort out all hard-coded copy in the page, supplement the corresponding multi-language key-value pairs in the international configuration file by business module; replace the page hard coding and realize dynamic copy rendering through the project's unified international hook to ensure the consistency of the full project international system.

## 7. General Development Engineering Problems

1. Unit test execution exceptions: Troubleshoot compatibility issues between the test environment and code, and prioritize ensuring test coverage of core business logic through various means such as adjusting execution command parameters, changing execution environments, and modifying output methods.
2. Version control operation lag: For operation time-consuming problems caused by large-size dependency directories, abandon full file operations and adopt a refined operation method of specifying files to improve the efficiency of version control operations.
3. Code inspection tool lag: Terminate the unresponsive code inspection process, verify the correctness of code specifications/types through manual review, prioritize the development of business functions, and then troubleshoot the root cause of tool execution exceptions.
4. Navigation lifecycle blind spots: On mobile screens that may stay mounted across tab, drawer, or stack transitions, do not assume local UI state resets on its own. Explicitly verify focus-time behavior for transient state such as spinners, disabled buttons, temporary banners, and dialog visibility.

## 8. UI Design System Implementation

1. Unified visual style: The development of all UI components follows the project design system, and the component appearance is realized by using specified visual effects and style attributes to ensure the visual consistency of the product.
2. Interface area division: Abandon the traditional solid border division method, realize interface area distinction through borderless methods such as hue offset and visual blur, fit the design style and improve the visual experience.
3. Text hierarchy design: Unify the project font library, distinguish the font size, letter spacing and other style attributes of text according to display scenarios (title/body/label, etc.), establish a clear text visual hierarchy, and improve readability.
