import java.util.*;

/**
 * =========================================================
 *  YourCookBook - Your Digital Companion
 * =========================================================
 * Data Structures used:
 *  1. HashMap          - Recipe storage (Hashing)
 *  2. Custom LinkedList- Favorites (Insert/Delete/Traverse/Search/Reverse)
 *  3. Stack            - Recipe steps display
 *  4. Queue            - Recently viewed (standard + Circular Queue)
 *  5. Linear Search    - Search recipes by name
 *  6. Binary Search    - Search on sorted recipe list
 *  7. Bubble Sort      - Sort recipes
 *  8. Merge Sort       - Advanced sort
 * =========================================================
 */
public class YourCookBook {

    static Scanner sc = new Scanner(System.in);

    // =========================================================
    // HASHING - Nested HashMap: Cuisine -> Category -> Recipes
    // =========================================================
    static Map<String, Map<String, List<String>>> recipeBook = new HashMap<>();

    // =========================================================
    // QUEUE - Recently viewed recipes (LinkedList-based Queue)
    // =========================================================
    static Queue<String> recentRecipes = new LinkedList<>();

    // =========================================================
    // CIRCULAR QUEUE - Fixed-size circular queue for last 5 viewed
    // =========================================================
    static String[] circularQueue = new String[5];
    static int cqFront = 0, cqRear = 0, cqCount = 0;

    static void circularEnqueue(String recipe) {
        if (cqCount == circularQueue.length) {
            cqFront = (cqFront + 1) % circularQueue.length;
            cqCount--;
        }
        circularQueue[cqRear] = recipe;
        cqRear = (cqRear + 1) % circularQueue.length;
        cqCount++;
    }

    static void showCircularQueue() {
        System.out.println("\n[Circular Queue] Last " + circularQueue.length + " Viewed (max):");
        if (cqCount == 0) { System.out.println("  None yet."); return; }
        int idx = cqFront;
        for (int i = 0; i < cqCount; i++) {
            System.out.println("  " + (i + 1) + ". " + circularQueue[idx]);
            idx = (idx + 1) % circularQueue.length;
        }
    }

    // =========================================================
    // LINKED LIST - Custom Node-based list for Favorites
    // Supports: Insert, Delete, Traverse, Search, Reverse
    // =========================================================
    static class Node {
        String recipe;
        Node next;
        Node(String recipe) { this.recipe = recipe; this.next = null; }
    }

    static Node favoritesHead = null;

    static void insertFavorite(String recipe) {
        Node newNode = new Node(recipe);
        if (favoritesHead == null) {
            favoritesHead = newNode;
        } else {
            Node temp = favoritesHead;
            while (temp.next != null) temp = temp.next;
            temp.next = newNode;
        }
        System.out.println("  ✔ Added to Favorites: " + recipeName(recipe));
    }

    static void deleteFavorite(String name) {
        if (favoritesHead == null) { System.out.println("  Favorites list is empty."); return; }
        if (recipeName(favoritesHead.recipe).equalsIgnoreCase(name.trim())) {
            favoritesHead = favoritesHead.next;
            System.out.println("  Removed: " + name); return;
        }
        Node prev = favoritesHead, curr = favoritesHead.next;
        while (curr != null) {
            if (recipeName(curr.recipe).equalsIgnoreCase(name.trim())) {
                prev.next = curr.next;
                System.out.println("  Removed: " + name); return;
            }
            prev = curr; curr = curr.next;
        }
        System.out.println("  Not found in Favorites.");
    }

    static void displayFavorites() {
        if (favoritesHead == null) { System.out.println("  No favorites yet."); return; }
        System.out.println("\n  ★ Your Favorite Recipes:");
        Node temp = favoritesHead;
        int i = 1;
        while (temp != null) {
            System.out.println("  " + i++ + ". " + recipeName(temp.recipe));
            temp = temp.next;
        }
    }

    static boolean searchFavorite(String name) {
        Node temp = favoritesHead;
        while (temp != null) {
            if (recipeName(temp.recipe).equalsIgnoreCase(name.trim())) return true;
            temp = temp.next;
        }
        return false;
    }

    static void reverseFavorites() {
        Node prev = null, curr = favoritesHead, next;
        while (curr != null) {
            next = curr.next;
            curr.next = prev;
            prev = curr;
            curr = next;
        }
        favoritesHead = prev;
        System.out.println("  ✔ Favorites list reversed.");
    }

    static String recipeName(String full) {
        return full.contains("->") ? full.split("->")[0].trim() : full.trim();
    }

    // =========================================================
    // MAIN
    // =========================================================
    public static void main(String[] args) {
        loadData();
        login();
        selectCuisine();
    }

    // =========================================================
    // LOGIN
    // =========================================================
    static void login() {
        System.out.println("╔══════════════════════════════════════════════════╗");
        System.out.println("║    YOUR COOK BOOK : YOUR DIGITAL COMPANION       ║");
        System.out.println("╚══════════════════════════════════════════════════╝");
        System.out.print("Enter Username: ");
        String user = sc.nextLine();
        System.out.print("Enter Password: ");
        sc.nextLine();
        System.out.println("\nLogin Successful! Welcome, " + user + "!");
    }

    // =========================================================
    // SELECT CUISINE
    // =========================================================
    static void selectCuisine() {
        while (true) {
            System.out.println("\n┌─────────────────────────┐");
            System.out.println("│      Choose Cuisine      │");
            System.out.println("└─────────────────────────┘");
            List<String> cuisines = new ArrayList<>(recipeBook.keySet());
            for (int i = 0; i < cuisines.size(); i++)
                System.out.println("  " + (i + 1) + ". " + cuisines.get(i));
            System.out.println("  F. ★ Favorites");
            System.out.println("  0. Exit");
            System.out.print("Choice: ");
            String input = sc.nextLine().trim();

            if (input.equalsIgnoreCase("0")) { finalPage(); return; }
            else if (input.equalsIgnoreCase("F")) favoritesMenu();
            else {
                try {
                    int choice = Integer.parseInt(input);
                    if (choice >= 1 && choice <= cuisines.size())
                        selectCategory(cuisines.get(choice - 1));
                } catch (NumberFormatException e) {
                    System.out.println("Invalid input.");
                }
            }
        }
    }

    // =========================================================
    // FAVORITES MENU
    // =========================================================
    static void favoritesMenu() {
        while (true) {
            System.out.println("\n┌──────────────────────┐");
            System.out.println("│   ★ Favorites Menu    │");
            System.out.println("└──────────────────────┘");
            System.out.println("  1. View Favorites        (Traverse)");
            System.out.println("  2. Remove a Favorite     (Delete)");
            System.out.println("  3. Search in Favorites   (Search)");
            System.out.println("  4. Reverse Favorites     (Reverse LL)");
            System.out.println("  0. Back");
            System.out.print("Choice: ");
            String input = sc.nextLine().trim();
            if (input.equals("0")) return;
            else if (input.equals("1")) displayFavorites();
            else if (input.equals("2")) {
                displayFavorites();
                System.out.print("  Enter recipe name to remove: ");
                deleteFavorite(sc.nextLine());
            }
            else if (input.equals("3")) {
                System.out.print("  Enter recipe name to search: ");
                String name = sc.nextLine();
                System.out.println("  " + (searchFavorite(name) ? "✔ Found in favorites!" : "✘ Not in favorites."));
            }
            else if (input.equals("4")) {
                reverseFavorites();
                displayFavorites();
            }
        }
    }

    // =========================================================
    // SELECT CATEGORY
    // =========================================================
    static void selectCategory(String cuisine) {
        Map<String, List<String>> categories = recipeBook.get(cuisine);
        while (true) {
            System.out.println("\n  " + cuisine + " - Categories:");
            List<String> catList = new ArrayList<>(categories.keySet());
            for (int i = 0; i < catList.size(); i++)
                System.out.println("  " + (i + 1) + ". " + catList.get(i));
            System.out.println("  0. Back");
            System.out.print("Choice: ");
            int choice = sc.nextInt(); sc.nextLine();
            if (choice == 0) return;
            if (choice >= 1 && choice <= catList.size())
                showRecipes(cuisine, catList.get(choice - 1));
        }
    }

    // =========================================================
    // SHOW RECIPES - Sorting + Searching
    // =========================================================
    static void showRecipes(String cuisine, String category) {
        List<String> recipes = new ArrayList<>(recipeBook.get(cuisine).get(category));

        // BUBBLE SORT
        bubbleSort(recipes);
        System.out.println("\n  Recipes [Bubble Sorted | O(n²)]:");
        for (int i = 0; i < recipes.size(); i++)
            System.out.println("  " + (i + 1) + ". " + recipeName(recipes.get(i)));

        // MERGE SORT
        List<String> msSorted = mergeSort(new ArrayList<>(recipes));
        System.out.println("\n  Recipes [Merge Sorted  | O(n log n)]:");
        for (int i = 0; i < msSorted.size(); i++)
            System.out.println("  " + (i + 1) + ". " + recipeName(msSorted.get(i)));

        // SEARCH
        System.out.println("\n  Search Options:");
        System.out.println("  1. Linear Search  [O(n)]");
        System.out.println("  2. Binary Search  [O(log n)]");
        System.out.print("  Choice: ");
        int searchChoice = sc.nextInt(); sc.nextLine();

        System.out.print("  Enter recipe name to search: ");
        String key = sc.nextLine();

        int pos = -1;
        if (searchChoice == 1) {
            pos = linearSearch(recipes, key);
            System.out.println("  [Linear Search] Scanned list sequentially.");
        } else if (searchChoice == 2) {
            List<String> names = new ArrayList<>();
            for (String r : msSorted) names.add(recipeName(r).toLowerCase());
            pos = binarySearch(names, key.toLowerCase());
            if (pos != -1) {
                String found = recipeName(msSorted.get(pos));
                pos = linearSearch(recipes, found);
            }
            System.out.println("  [Binary Search] Used divide-and-conquer on sorted list.");
        }

        if (pos != -1) {
            String recipe = recipes.get(pos);
            System.out.println("\n  ✔ Recipe Found:");
            displaySteps(recipe);

            recentRecipes.add(recipeName(recipe));
            circularEnqueue(recipeName(recipe));

            System.out.print("\n  Add to Favorites? (Y/N): ");
            if (sc.nextLine().trim().equalsIgnoreCase("Y"))
                insertFavorite(recipe);
        } else {
            System.out.println("  ✘ Recipe not found.");
        }

        showRecent();
        showCircularQueue();
    }

    // =========================================================
    // DISPLAY STEPS USING STACK
    // =========================================================
    static void displaySteps(String recipe) {
        String[] parts = recipe.split("->");
        System.out.println("\n  ═══ " + parts[0].trim() + " ═══");
        String[] steps = parts.length > 1 ? parts[1].split("→") : new String[]{"No steps available"};

        Stack<String> stack = new Stack<>();
        for (String step : steps) stack.push(step.trim());

        List<String> ordered = new ArrayList<>();
        while (!stack.isEmpty()) ordered.add(0, stack.pop());

        System.out.println("  Steps [Stack Push→Pop | O(n)]:");
        for (int i = 0; i < ordered.size(); i++)
            System.out.println("    Step " + (i + 1) + ": " + ordered.get(i));
    }

    // =========================================================
    // LINEAR SEARCH - O(n)
    // =========================================================
    static int linearSearch(List<String> list, String key) {
        for (int i = 0; i < list.size(); i++)
            if (list.get(i).toLowerCase().contains(key.toLowerCase())) return i;
        return -1;
    }

    // =========================================================
    // BINARY SEARCH - O(log n)
    // =========================================================
    static int binarySearch(List<String> sortedNames, String key) {
        int low = 0, high = sortedNames.size() - 1;
        while (low <= high) {
            int mid = (low + high) / 2;
            int cmp = sortedNames.get(mid).compareTo(key);
            if (cmp == 0) return mid;
            else if (cmp < 0) low = mid + 1;
            else high = mid - 1;
        }
        for (int i = 0; i < sortedNames.size(); i++)
            if (sortedNames.get(i).contains(key)) return i;
        return -1;
    }

    // =========================================================
    // BUBBLE SORT - O(n²)
    // =========================================================
    static void bubbleSort(List<String> list) {
        for (int i = 0; i < list.size(); i++)
            for (int j = 0; j < list.size() - i - 1; j++)
                if (list.get(j).compareTo(list.get(j + 1)) > 0) {
                    String temp = list.get(j);
                    list.set(j, list.get(j + 1));
                    list.set(j + 1, temp);
                }
    }

    // =========================================================
    // MERGE SORT - O(n log n)
    // =========================================================
    static List<String> mergeSort(List<String> list) {
        if (list.size() <= 1) return list;
        int mid = list.size() / 2;
        List<String> left  = mergeSort(new ArrayList<>(list.subList(0, mid)));
        List<String> right = mergeSort(new ArrayList<>(list.subList(mid, list.size())));
        return merge(left, right);
    }

    static List<String> merge(List<String> left, List<String> right) {
        List<String> result = new ArrayList<>();
        int i = 0, j = 0;
        while (i < left.size() && j < right.size()) {
            if (left.get(i).compareTo(right.get(j)) <= 0) result.add(left.get(i++));
            else result.add(right.get(j++));
        }
        while (i < left.size())  result.add(left.get(i++));
        while (j < right.size()) result.add(right.get(j++));
        return result;
    }

    // =========================================================
    // SHOW RECENTLY VIEWED - Queue FIFO
    // =========================================================
    static void showRecent() {
        System.out.println("\n  Recently Viewed [Queue - FIFO]:");
        if (recentRecipes.isEmpty()) { System.out.println("  None yet."); return; }
        Queue<String> temp = new LinkedList<>(recentRecipes);
        int i = 1;
        while (!temp.isEmpty())
            System.out.println("  " + i++ + ". " + temp.poll());
    }

    // =========================================================
    // FINAL PAGE
    // =========================================================
    static void finalPage() {
        System.out.println("\n╔══════════════════════════════════════╗");
        System.out.println("║  Thank you for using YOUR COOK BOOK! ║");
        System.out.println("║          Happy Cooking ❤️             ║");
        System.out.println("╚══════════════════════════════════════╝");
    }

    // =========================================================
    // LOAD DATA
    // =========================================================
    static void loadData() {

        // INDIAN
        Map<String, List<String>> indian = new HashMap<>();
        indian.put("Snacks", Arrays.asList(
                "Samosa -> Boil potato → Fill → Fry",
                "Pakora -> Mix batter → Fry",
                "Vada -> Grind dal → Shape → Fry"));
        indian.put("Meals", Arrays.asList(
                "Biryani -> Cook rice → Add masala → Steam",
                "Paneer Butter Masala -> Make gravy → Add paneer",
                "Dal Tadka -> Boil dal → Temper"));
        indian.put("Desserts", Arrays.asList(
                "Gulab Jamun -> Fry balls → Sugar syrup",
                "Kheer -> Boil milk → Add rice",
                "Rasgulla -> Make chenna → Sugar syrup"));
        recipeBook.put("Indian", indian);

        // ITALIAN
        Map<String, List<String>> italian = new HashMap<>();
        italian.put("Snacks", Arrays.asList(
                "Bruschetta -> Toast bread → Add tomato",
                "Arancini -> Stuff rice balls → Fry"));
        italian.put("Meals", Arrays.asList(
                "Pizza -> Prepare dough → Add toppings → Bake",
                "Pasta -> Boil pasta → Add sauce"));
        italian.put("Desserts", Arrays.asList(
                "Tiramisu -> Layer cream → Coffee soak",
                "Gelato -> Mix milk → Freeze"));
        recipeBook.put("Italian", italian);

        // CHINESE
        Map<String, List<String>> chinese = new HashMap<>();
        chinese.put("Snacks", Arrays.asList(
                "Spring Rolls -> Fill veggies → Fry",
                "Dumplings -> Fill dough → Steam"));
        chinese.put("Meals", Arrays.asList(
                "Fried Rice -> Stir fry rice → Add sauce",
                "Noodles -> Boil noodles → Stir fry"));
        chinese.put("Desserts", Arrays.asList(
                "Sesame Balls -> Fill paste → Fry",
                "Fortune Cookies -> Bake batter"));
        recipeBook.put("Chinese", chinese);

        // MEXICAN
        Map<String, List<String>> mexican = new HashMap<>();
        mexican.put("Snacks", Arrays.asList(
                "Nachos -> Add cheese → Bake",
                "Quesadilla -> Fill tortilla → Grill"));
        mexican.put("Meals", Arrays.asList(
                "Tacos -> Fill tortilla → Add toppings",
                "Burrito -> Wrap rice and beans"));
        mexican.put("Desserts", Arrays.asList(
                "Churros -> Fry dough → Sugar coat",
                "Flan -> Bake custard"));
        recipeBook.put("Mexican", mexican);

        // JAPANESE
        Map<String, List<String>> japanese = new HashMap<>();
        japanese.put("Snacks", Arrays.asList(
                "Onigiri -> Shape rice → Fill",
                "Takoyaki -> Batter → Cook balls"));
        japanese.put("Meals", Arrays.asList(
                "Sushi -> Roll rice → Add fish",
                "Ramen -> Cook broth → Add noodles"));
        japanese.put("Desserts", Arrays.asList(
                "Mochi -> Pound rice → Fill paste",
                "Dorayaki -> Pancake → Sweet filling"));
        recipeBook.put("Japanese", japanese);
    }
}
