# FODMAP Checker for Purdue Dining Courts

A Java Swing program that tells you if a food at a Purdue dining court on a date has low-FODMAPs

## Problem

Purdue doesn't have a Low-FODMAP filter for students suffering from medical conditions such as IBS

## How it Works

The program requests the API for all food items' ingredients from the user input dining court and date. It then compares all the ingredients of a food item with a pre-determined list of trigger foods. If there's a match, then it's not a safe food and is flagged in the Java Swing UI, and vice versa.

![System diagram](docs/diagram.png)

## Tech Stack

- **Language:** Java (Version 25 or Newer Required)
- **Libraries/Tools:** `java.net.http` (HTTP requests), Gson (JSON parsing), `java.time` (dates), Swing UI
- **Data Storage:** `triggers.txt`, a text file of high-FODMAP ingredient keywords, one per line
- **Data Source:** Purdue Dining API
  - Menu: `https://api.hfs.purdue.edu/menus/v2/locations/{court}/{date}`
  - Ingredients: `https://api.hfs.purdue.edu/menus/v2/items/{itemID}`
  - Requests use the header `Accept: application/json` to get JSON back
- **Trigger list source:** Monash University's high-FODMAP foods list

## Setup

1. Before starting, run
   ```
   java -version
   ```
   and make sure it is 25 or above. Clone the repo with
   ```
   git clone https://github.com/whoagain8/low-fodmap-purdue.git
   ```
   Then go into the folder with
   ```
   cd low-fodmap-purdue
   ```
2. From the root folder, use
   ```
   java -cp lib/gson-2.15.0.jar src/Main.java
   ```
3. Input the name of the dining court in the first text field and the date (YYYY-MM-DD) into the second field
4. Click the "Check" button
5. Wait for a few seconds
6. A list of foods should appear

## Example

Type "Earhart" into the first text field and "2026-11-16" in the second one. Then, click the "Check" button. After a few seconds, you should see something like:

```
Scrambled Eggs: NOT SAFE -> milk
Mexican Egg Bake: NOT SAFE -> garlic,onion,milk
Sausage Links: SAFE
Potato Gems: SAFE
...
```

## Roadmap

- [x] Fetch Menu
- [x] Check Ingredients
- [x] Add Labels (SAFE, NOT SAFE, INGREDIENTS NOT KNOWN)
- [x] Swing UI
- [ ] Suggest a full low-FODMAP meal
- [ ] Sending notifications
- [ ] Using the Allergens filter
- [ ] Fixing Frozen window issue

### Known Limitations

- The window freezes while the program makes the API calls
- Items with no ingredient list are labelled "INGREDIENTS NOT KNOWN" because it's safer to tell the user that the program cannot tell them whether the food is safe or not
- The trigger list is not exhaustive

## Project Structure

    src/                       Java source code
    docs/diagram.png           System diagram
    docs/diagram.drawio        Diagram source file
    docs/eisenhower-matrix.pdf Eisenhower Matrix
    triggers.txt               High-FODMAP ingredient keywords

## Demo

https://github.com/whoagain8/low-fodmap-purdue

## Disclaimer

This is a screening tool, not medical advice. It matches ingredient keywords and does not account for serving sizes, which also affect FODMAP content. Always check with dining court staff if you are unsure about an item.
