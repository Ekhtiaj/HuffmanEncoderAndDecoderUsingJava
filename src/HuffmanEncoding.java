import java.util.*;

public class HuffmanEncoding {
    public static void main(String[] args) {
        // Input string: "BCCABBDDAECCBBAEDDCC"
        String input = "BCCABBDDAECCBBAEDDCC";
        System.out.println("Input String: '" + input + "'");  // Debugging: Show the input string with quotes for clarity

        // Step 1: Calculate Frequency of each character
        Map<Character, Integer> frequencyMap = calculateFrequency(input);
        System.out.println("Frequency Map: " + frequencyMap);  // Debugging: Show frequency map

        // Step 2: Build Huffman Tree
        Node root = buildHuffmanTree(frequencyMap);

        // Step 3: Generate Huffman Codes
        Map<Character, String> huffmanCodes = new HashMap<>();
        generateHuffmanCodes(root, "", huffmanCodes);
        System.out.println("Huffman Codes: " + huffmanCodes);  // Debugging: Show generated Huffman codes

        // Step 4: Encode the input string
        StringBuilder encodedString = new StringBuilder();
        for (char c : input.toCharArray()) {
            encodedString.append(huffmanCodes.get(c));
        }

        System.out.println("Encoded Output (Binary): " + encodedString);  // Show the final encoded binary string
    }

    // Step 1: Calculate Frequency of each character
    private static Map<Character, Integer> calculateFrequency(String input) {
        Map<Character, Integer> frequencyMap = new HashMap<>();
        // Trim the input and remove any unwanted whitespace or invisible characters
        input = input.trim();
        System.out.println("Trimmed Input String: '" + input + "'");  // Debugging: Show the cleaned-up string

        for (char c : input.toCharArray()) {
            frequencyMap.put(c, frequencyMap.getOrDefault(c, 0) + 1);
        }
        return frequencyMap;
    }

    // Step 2: Build the Huffman Tree
    private static Node buildHuffmanTree(Map<Character, Integer> frequencyMap) {
        PriorityQueue<Node> queue = new PriorityQueue<>(Comparator.comparingInt(Node::getFrequency));

        // Step 2.1: Create a leaf node for each character and add it to the priority queue
        for (Map.Entry<Character, Integer> entry : frequencyMap.entrySet()) {
            queue.add(new Node(entry.getKey(), entry.getValue()));
        }

        // Step 2.2: Build the tree
        while (queue.size() > 1) {
            Node left = queue.poll();
            Node right = queue.poll();

            Node parent = new Node('\0', left.getFrequency() + right.getFrequency());
            parent.setLeft(left);
            parent.setRight(right);

            queue.add(parent);
        }

        return queue.poll();  // Root of the Huffman Tree
    }

    // Step 3: Generate Huffman Codes
    private static void generateHuffmanCodes(Node node, String code, Map<Character, String> huffmanCodes) {
        if (node == null) {
            return;
        }

        // Step 3.1: If it's a leaf node, store the code
        if (node.isLeaf()) {
            huffmanCodes.put(node.getCharacter(), code);
        }

        // Step 3.2: Recurse to the left and right child
        generateHuffmanCodes(node.getLeft(), code + "0", huffmanCodes);
        generateHuffmanCodes(node.getRight(), code + "1", huffmanCodes);
    }

    // Node class for Huffman Tree
    static class Node {
        private char character;
        private int frequency;
        private Node left;
        private Node right;

        public Node(char character, int frequency) {
            this.character = character;
            this.frequency = frequency;
            this.left = null;
            this.right = null;
        }

        public char getCharacter() {
            return character;
        }

        public int getFrequency() {
            return frequency;
        }

        public Node getLeft() {
            return left;
        }

        public void setLeft(Node left) {
            this.left = left;
        }

        public Node getRight() {
            return right;
        }

        public void setRight(Node right) {
            this.right = right;
        }

        public boolean isLeaf() {
            return left == null && right == null;
        }
    }
}
