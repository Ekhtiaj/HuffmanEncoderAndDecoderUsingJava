import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.util.*;

public class HuffmanCodingGUI extends JFrame {
    private JTextArea textArea;
    private JButton loadButton, encodeButton, decodeButton, saveButton;
    private JTextField inputTextField;  // For direct string input
    private String loadedFileContent = "";
    private String encodedContent = "";
    private String decodedContent = "";
    private String lastAction = ""; // Track the last action: "encode" or "decode"

    // Constructor to set up the GUI
    public HuffmanCodingGUI() {
        setTitle("Huffman Coding");
        setSize(600, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // Text area to show file contents and results
        textArea = new JTextArea();
        textArea.setEditable(false);
        JScrollPane scrollPane = new JScrollPane(textArea);
        add(scrollPane, BorderLayout.CENTER);

        // Panel for buttons and input field
        JPanel panel = new JPanel();
        panel.setLayout(new FlowLayout());

        loadButton = new JButton("Load File");
        encodeButton = new JButton("Encode");
        decodeButton = new JButton("Decode");
        saveButton = new JButton("Save File");

        inputTextField = new JTextField(20);  // For user to input text directly

        panel.add(loadButton);
        panel.add(inputTextField);
        panel.add(encodeButton);
        panel.add(decodeButton);
        panel.add(saveButton);

        add(panel, BorderLayout.SOUTH);

        // Action listeners
        loadButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                loadFile();
            }
        });

        encodeButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                encodeFile();
            }
        });

        decodeButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                decodeFile();
            }
        });

        saveButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                saveFile();
            }
        });
    }

    private void loadFile() {
        JFileChooser fileChooser = new JFileChooser();
        int returnValue = fileChooser.showOpenDialog(this);
        if (returnValue == JFileChooser.APPROVE_OPTION) {
            File file = fileChooser.getSelectedFile();
            try {
                BufferedReader reader = new BufferedReader(new FileReader(file));
                StringBuilder content = new StringBuilder();
                String line;
                while ((line = reader.readLine()) != null) {
                    content.append(line).append("\n");
                }
                loadedFileContent = content.toString();
                textArea.setText("Input Value:\n" + loadedFileContent);  // Display loaded content
            } catch (IOException ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(this, "Error loading file", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void encodeFile() {
        String input = inputTextField.getText().isEmpty() ? loadedFileContent : inputTextField.getText();
        if (input.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please load or input a text first.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        Map<Character, Integer> frequencyMap = calculateFrequency(input);
        HuffmanTree huffmanTree = new HuffmanTree(frequencyMap);
        huffmanTree.buildTree();
        Map<Character, String> huffmanCodes = huffmanTree.generateCodes();

        StringBuilder encodedBinary = new StringBuilder();
        for (char c : input.toCharArray()) {
            encodedBinary.append(huffmanCodes.get(c));
        }

        encodedContent = encodedBinary.toString();
        lastAction = "encode";  // Set last action to encode

        textArea.setText("Input:\n" + input + "\n\nEncoded Output (Binary):\n" + encodedContent);
    }

    private void decodeFile() {
        if (encodedContent.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please encode a file or input first.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        Map<Character, Integer> frequencyMap = calculateFrequency(loadedFileContent);
        HuffmanTree huffmanTree = new HuffmanTree(frequencyMap);
        huffmanTree.buildTree();

        StringBuilder decodedText = new StringBuilder();
        Node currentNode = huffmanTree.getRoot();

        for (int i = 0; i < encodedContent.length(); i++) {
            currentNode = encodedContent.charAt(i) == '0' ? currentNode.getLeft() : currentNode.getRight();

            if (currentNode.isLeaf()) {
                decodedText.append(currentNode.getCharacter());
                currentNode = huffmanTree.getRoot();
            }
        }

        decodedContent = decodedText.toString();
        lastAction = "decode";  // Set last action to decode

        textArea.setText("Encoded Binary:\n" + encodedContent + "\n\nDecoded Output:\n" + decodedContent);
    }

    private void saveFile() {
        if (lastAction.equals("encode") && !encodedContent.isEmpty()) {
            saveBinaryFile();  // Save the encoded content as .bin
        } else if (lastAction.equals("decode") && !decodedContent.isEmpty()) {
            saveTextFile();  // Save the decoded content as .txt
        } else {
            JOptionPane.showMessageDialog(this, "No content to save.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void saveBinaryFile() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Save Encoded File as .bin");
        fileChooser.setSelectedFile(new File("encodedOutput.bin"));
        int returnValue = fileChooser.showSaveDialog(this);
        if (returnValue == JFileChooser.APPROVE_OPTION) {
            File file = fileChooser.getSelectedFile();
            try (FileOutputStream fos = new FileOutputStream(file)) {
                // Convert the binary string to byte array and write it to the file
                byte[] byteArray = getByteArrayFromBinaryString(encodedContent);
                fos.write(byteArray);
                JOptionPane.showMessageDialog(this, "Encoded file saved successfully as .bin", "Success", JOptionPane.INFORMATION_MESSAGE);
            } catch (IOException ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(this, "Error saving encoded file", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private byte[] getByteArrayFromBinaryString(String binaryString) {
        // Padding to make the length of the binary string a multiple of 8
        int paddingLength = 8 - (binaryString.length() % 8);
        if (paddingLength != 8) {
            // Pad with zeros at the end
            binaryString = binaryString + "0".repeat(paddingLength);
        }

        // Number of bytes needed
        int byteArrayLength = binaryString.length() / 8;
        byte[] byteArray = new byte[byteArrayLength];

        // Convert each 8-bit segment of the binary string to a byte
        for (int i = 0; i < byteArrayLength; i++) {
            String byteStr = binaryString.substring(i * 8, (i + 1) * 8); // Get 8 bits
            byteArray[i] = (byte) Integer.parseInt(byteStr, 2); // Convert binary to byte
        }

        return byteArray;
    }



    private void saveTextFile() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Save Decoded File as .txt");
        fileChooser.setSelectedFile(new File("decodedOutput.txt"));
        int returnValue = fileChooser.showSaveDialog(this);
        if (returnValue == JFileChooser.APPROVE_OPTION) {
            File file = fileChooser.getSelectedFile();
            try (BufferedWriter writer = new BufferedWriter(new FileWriter(file))) {
                writer.write(decodedContent);
                JOptionPane.showMessageDialog(this, "Decoded file saved successfully as .txt", "Success", JOptionPane.INFORMATION_MESSAGE);
            } catch (IOException ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(this, "Error saving decoded file", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }



    private Map<Character, Integer> calculateFrequency(String input) {
        Map<Character, Integer> frequencyMap = new HashMap<>();
        for (char c : input.toCharArray()) {
            frequencyMap.put(c, frequencyMap.getOrDefault(c, 0) + 1);
        }
        return frequencyMap;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                new HuffmanCodingGUI().setVisible(true);
            }
        });
    }
}

class HuffmanTree {
    private final Map<Character, Integer> frequencyMap;
    private Node root;

    public HuffmanTree(Map<Character, Integer> frequencyMap) {
        this.frequencyMap = frequencyMap;
    }

    public void buildTree() {
        PriorityQueue<Node> queue = new PriorityQueue<>(Comparator.comparingInt(Node::getFrequency));
        for (Map.Entry<Character, Integer> entry : frequencyMap.entrySet()) {
            queue.add(new Node(entry.getKey(), entry.getValue()));
        }

        while (queue.size() > 1) {
            Node left = queue.poll();
            Node right = queue.poll();
            Node parent = new Node('\0', left.getFrequency() + right.getFrequency());
            parent.setLeft(left);
            parent.setRight(right);
            queue.add(parent);
        }

        root = queue.poll();
    }

    public Map<Character, String> generateCodes() {
        Map<Character, String> huffmanCodes = new HashMap<>();
        generateCodesFromNode(root, "", huffmanCodes);
        return huffmanCodes;
    }

    private void generateCodesFromNode(Node node, String code, Map<Character, String> huffmanCodes) {
        if (node == null) return;
        if (node.isLeaf()) {
            huffmanCodes.put(node.getCharacter(), code);
        }
        generateCodesFromNode(node.getLeft(), code + '0', huffmanCodes);
        generateCodesFromNode(node.getRight(), code + '1', huffmanCodes);
    }

    public Node getRoot() {
        return root;
    }
}

class Node {
    private final char character;
    private final int frequency;
    private Node left;
    private Node right;

    public Node(char character, int frequency) {
        this.character = character;
        this.frequency = frequency;
    }

    public boolean isLeaf() {
        return left == null && right == null;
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
}
