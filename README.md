

#  JUnit 5: Data-Driven Testing & Conditional Assumptions

## Overview

Writing a separate test method for every possible input is inefficient. This project demonstrates **Data-Driven Testing**, where a single test method is executed multiple times with different sets of data, and **Assumptions**, which allow tests to be skipped dynamically based on the environment.

---

## ️ Core Concepts

### 1. Parameterized Tests (`@ParameterizedTest`)

Instead of writing four different tests for four bad usernames, we use `@ValueSource`.

* **`@ValueSource`**: Passes a simple array of values (Strings, ints, etc.) to the test method one by one.
* **`@CsvSource`**: Used for testing methods that require multiple inputs or an input and an expected output. It parses "Comma Separated Values," making it perfect for testing logic like discount calculations.

### 2. Assumptions (`assumeTrue`)

Unlike `Assertions` (which fail a test if the condition isn't met), **Assumptions** simply abort the test.

* If `assumeTrue(os.contains("Windows"))` fails on a Mac, the test is marked as **Skipped**, not **Failed**.
* This is essential for tests that depend on specific databases, OS environments, or API keys that might not be available on every developer's machine.

---
This code provides excellent examples of advanced JUnit 5 features: **Parameterized Tests** (using both single values and CSV data pairs) and **Assumptions** (for conditional test execution).

Here are the architectural and sequence diagrams illustrating how these features work within the JUnit 5 architecture.

---

### 1. High-Level Architecture: Parameterized Tests & Assumptions

This diagram illustrates how JUnit 5 handles these advanced features.

**Key Concepts Highlighted:**

* **Data Sources:** Annotations like `@ValueSource` and `@CsvSource` act as static data providers defined directly in the test code.
* **Parameter Resolver:** An internal JUnit component that reads these data sources and dynamically injects the values into the test method arguments at runtime.
* **Assumption Verification:** Before executing the main test logic, JUnit checks any `assumeTrue/False` statements. If an assumption fails, the test is aborted (skipped), not marked as a failure.

```mermaid
graph TD
    subgraph Production_Code ["Production Code"]
        US["UserService Class"]
        M1["isValidUser()"]
        M2["getDiscount()"]
        US --> M1
        US --> M2
    end

    subgraph Test_Code ["Test Code (UserServiceTest)"]
        UST["UserServiceTest Class"]

        subgraph Parameterized_1 ["Parameterized Test 1"]
            PT1["testInvalidUsernames()"]
            VS["@ValueSource"]
            PT1 -.-> VS
        end

        subgraph Parameterized_2 ["Parameterized Test 2"]
            PT2["testDiscounts()"]
            CS["@CsvSource"]
            PT2 -.-> CS
        end

        subgraph Conditional_Test ["Conditional Test"]
            CT["testOnlyOnWindows()"]
            Assume["Assumptions.assumeTrue()"]
            CT --> Assume
        end

        UST --> PT1
        UST --> PT2
        UST --> CT
    end

    subgraph JUnit_Platform ["JUnit 5 Framework Platform"]
        Engine["JUnit Jupiter Engine"]
        Resolver["Parameter Resolver"]
    end

%% Relationships
    Engine -- "1. Discovers" --> UST

    VS -.-> |"2. Provide Data"| Resolver
    CS -.-> |"2. Provide Data"| Resolver

    Resolver -- "3. Injects Args (Loop)" --> PT1
    Resolver -- "3. Injects Args (Loop)" --> PT2

    PT1 -- "4. Asserts" --> M1
    PT2 -- "4. Asserts" --> M2

    Engine -- "Executes" --> CT
    Assume -.-> |"Abort if false"| Engine

%% UNIVERSAL THEME STYLING
    style US fill:#bbdefb,stroke:#0d47a1,stroke-width:2px,color:#000
    style UST fill:#c8e6c9,stroke:#1b5e20,stroke-width:2px,color:#000
    style VS fill:#fff9c4,stroke:#fbc02d,stroke-dasharray: 5 5,color:#000
    style CS fill:#fff9c4,stroke:#fbc02d,stroke-dasharray: 5 5,color:#000
    style Engine fill:#e1bee7,stroke:#4a148c,stroke-width:2px,color:#000
    style Resolver fill:#d1c4e9,stroke:#673ab7,stroke-width:2px,color:#000
```

---

### 2. Sequence Diagram: Parameterized Test Execution Flow

This diagram focuses specifically on the `testDiscounts` method to show how the `@CsvSource` data is iterated and injected.

**Key Takeaway:** Notice that the test engine controls the loop. It calls the *same* test method multiple times, injecting different arguments from the CSV source in each iteration.

```mermaid
sequenceDiagram
    autonumber
    participant Engine as "JUnit Test Engine"
    participant TestClass as "UserServiceTest"
    participant Svc as "UserService"

    Note over Engine, Svc:  START PARAMETERIZED TEST: testDiscounts()

%% --- ITERATION 1 ---
    Note over Engine, Svc:  Iteration 1: Input [25, 0]
    Engine->>TestClass: invoke testDiscounts(25, 0)
    activate TestClass
    TestClass->>Svc: getDiscount(25)
    activate Svc
    Svc-->>TestClass: return 0
    deactivate Svc
    TestClass->>TestClass: assertEquals(0, 0)
    TestClass-->>Engine: Iteration 1 Finished
    deactivate TestClass

%% --- ITERATION 2 ---
    Note over Engine, Svc:  Iteration 2: Input [65, 20]
    Engine->>TestClass: invoke testDiscounts(65, 20)
    activate TestClass
    TestClass->>Svc: getDiscount(65)
    activate Svc
    Svc-->>TestClass: return 20
    deactivate Svc
    TestClass->>TestClass: assertEquals(20, 20)
    TestClass-->>Engine: Iteration 2 Finished
    deactivate TestClass

%% --- ITERATION 3 ---
    Note over Engine, Svc:  Iteration 3: Input [70, 20]
    Engine->>TestClass: invoke testDiscounts(70, 20)
    activate TestClass
    TestClass->>Svc: getDiscount(70)
    activate Svc
    Svc-->>TestClass: return 20
    deactivate Svc
    TestClass->>TestClass: assertEquals(20, 20)
    TestClass-->>Engine: Iteration 3 Finished
    deactivate TestClass

    Note over Engine, Svc:  ALL ITERATIONS COMPLETE
```
---

## Component Reference

### `UserService.java`

A clean service containing business rules:

* **Validation**: Usernames must be at least 5 characters.
* **Logic**: Senior citizens (age > 60) get a 20% discount.
* **Error Handling**: Throws an `IllegalArgumentException` for negative ages.

### `UserServiceTest.java`

* **`testInvalidUsernames`**: Demonstrates `@ValueSource`. JUnit runs this 4 times with the strings provided.
* **`testDiscounts`**: Demonstrates `@CsvSource`. It maps the first value in the string to `age` and the second to `expectedDiscount`.
* **`testOnlyOnWindows`**: Demonstrates environment-specific testing.

---

##  Key Takeaways

* **DRY (Don't Repeat Yourself)**: Parameterized tests dramatically reduce code duplication in your test suite.
* **Boundary Testing**: Notice how the `@CsvSource` tests the "Boundary" of the discount logic (25 vs 65). This is a core testing principle called **Boundary Value Analysis**.
* **Flexibility**: Assumptions allow your test suite to be portable across different Operating Systems and environments.
- **Validation Method (`isValidUser`)**:
    - Ensures usernames are not null and have at least 5 characters.
    - Example: `"John"` → false, `"Johnny"` → true.
- **Discount Method (`getDiscount`)**:
    - Throws an exception if age is negative (invalid input).
    - Gives a 20% discount for senior citizens (age > 60).
    - Otherwise, no discount.
- **Exceptions**:
    - `IllegalArgumentException` is used to signal invalid input.
- **Parameterized Tests**:
    - `@ValueSource`: Runs the same test with multiple single values.
    - `@CsvSource`: Runs the same test with multiple sets of input/output pairs.
- **Assertions**:
    - `assertFalse()`: Checks that a condition is false.
    - `assertEquals()`: Checks that two values are equal.
    - `assertTrue()`: Checks that a condition is true.
- **Assumptions**:
    - `assumeTrue()`: Skips a test if the condition is not met (instead of failing).
- **OS-Specific Testing**: Useful when certain logic only applies to Windows, Linux, or Mac.

---

 Example Output when running tests:
```
Advanced User Service Tests ✔
  Check multiple invalid usernames ✔
  testDiscounts ✔
  testOnlyOnWindows ✔
  Running Windows-specific logic...

  testOnlyOnWindows (skipped if not Windows) ⚠
```

---

