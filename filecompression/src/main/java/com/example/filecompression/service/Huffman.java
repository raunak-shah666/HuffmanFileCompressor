package com.example.filecompression.service;

import java.io.*;
import java.util.*;

public class Huffman {

    private static class Node implements Serializable, Comparable<Node> {
        Byte data;
        int freq;
        Node left, right;

        Node(Byte data, int freq) {
            this.data = data;
            this.freq = freq;
        }

        public int compareTo(Node other) {
            return this.freq - other.freq;
        }
    }

    private transient Map<Byte, String> codes = new HashMap<>();
    private transient Node root;

    public byte[] compress(byte[] input) throws IOException {
        Map<Byte, Integer> freqMap = new HashMap<>();
        for (byte b : input)
            freqMap.put(b, freqMap.getOrDefault(b, 0) + 1);

        PriorityQueue<Node> pq = new PriorityQueue<>();
        for (Map.Entry<Byte, Integer> entry : freqMap.entrySet())
            pq.add(new Node(entry.getKey(), entry.getValue()));

        while (pq.size() > 1) {
            Node left = pq.poll();
            Node right = pq.poll();
            Node parent = new Node(null, left.freq + right.freq);
            parent.left = left;
            parent.right = right;
            pq.add(parent);
        }

        root = pq.poll();
        buildCodes(root, "");

        StringBuilder bitString = new StringBuilder();
        for (byte b : input)
            bitString.append(codes.get(b));

        int bitLength = bitString.length();
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        ObjectOutputStream oos = new ObjectOutputStream(baos);

        // Serialize the Huffman Tree
        oos.writeObject(root);

        // Write bit length
        oos.writeInt(bitLength);

        // Write the bits as bytes
        for (int i = 0; i < bitString.length(); i += 8) {
            String byteStr = bitString.substring(i, Math.min(bitString.length(), i + 8));
            oos.write((byte) Integer.parseInt(byteStr, 2));
        }

        oos.close();
        return baos.toByteArray();
    }

    public byte[] decompress(byte[] compressedData) throws IOException, ClassNotFoundException {
        ByteArrayInputStream bais = new ByteArrayInputStream(compressedData);
        ObjectInputStream ois = new ObjectInputStream(bais);

        // Deserialize Huffman Tree
        root = (Node) ois.readObject();

        // Read bit length
        int bitLength = ois.readInt();

        // Read compressed bytes
        StringBuilder bitString = new StringBuilder();
        int nextByte;
        while ((nextByte = ois.read()) != -1) {
            String bits = String.format("%8s", Integer.toBinaryString(nextByte & 0xFF)).replace(' ', '0');
            bitString.append(bits);
        }
        bitString.setLength(bitLength);  // Remove padding

        List<Byte> outputBytes = new ArrayList<>();
        Node current = root;
        for (int i = 0; i < bitString.length(); i++) {
            current = bitString.charAt(i) == '0' ? current.left : current.right;
            if (current.data != null) {
                outputBytes.add(current.data);
                current = root;
            }
        }

        byte[] output = new byte[outputBytes.size()];
        for (int i = 0; i < outputBytes.size(); i++)
            output[i] = outputBytes.get(i);

        return output;
    }

    private void buildCodes(Node node, String code) {
        if (node == null) return;
        if (node.data != null) {
            codes.put(node.data, code);
        }
        buildCodes(node.left, code + '0');
        buildCodes(node.right, code + '1');
    }
}
