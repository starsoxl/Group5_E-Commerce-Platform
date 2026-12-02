package ds;

import java.util.ArrayList;
import java.util.List;

import db.ShippidieDAO;

public class CartLinkedList {

    public static class Node {
        public ShippidieDAO.CartRow data;
        public Node next;

        public Node(ShippidieDAO.CartRow data) {
            this.data = data;
            this.next = null;
        }
    }

    private Node head;
    private int size;

    public CartLinkedList() {
        this.head = null;
        this.size = 0;
    }

    public void add(ShippidieDAO.CartRow item) {
        Node newNode = new Node(item);
        if (head == null) {
            head = newNode;
        } else {
            Node current = head;
            while (current.next != null) {
                current = current.next;
            }
            current.next = newNode;
        }
        size++;
    }

    public List<ShippidieDAO.CartRow> toList() {
        List<ShippidieDAO.CartRow> list = new ArrayList<>();
        Node current = head;
        while (current != null) {
            list.add(current.data);
            current = current.next;
        }
        return list;
    }

    public int size() { return size; }
    public boolean isEmpty() { return head == null; }
}