package datastructure;
/*
 * Ngan xep (Stack) tu cai dat bang danh sach lien ket hai chieu noi bo.
 * Ho tro day du thao tac LIFO o dinh (push, pop, peek) trong O(1)
 * va loai bo phan tu cu nhat o day (removeBottom) trong O(1) khi gioi han bo nho lich su.
 **/
public class CustomStack<T> {
    private static class Node<E> {
        final E data;
        Node<E> prev;
        Node<E> next;

        Node(E data) {
            this.data = data;
        }
    }

    private Node<T> top;
    private Node<T> bottom;
    private int size;

    // Day phan tu moi len dinh ngan xep (O(1))
    public void push(T item) {
        Node<T> newNode = new Node<>(item);
        if (top == null) {
            top = bottom = newNode;
        } else {
            newNode.prev = top;
            top.next = newNode;
            top = newNode;
        }
        size++;
    }

    // Lay va xoa phan tu o dinh ngan xep, tra ve null neu ngan xep rong
    public T pop() {
        if (isEmpty()) {
            return null;
        }
        T value = top.data;
        if (top == bottom) {
            top = bottom = null;
        } else {
            top = top.prev;
            top.next = null;
        }
        size--;
        return value;
    }
    // Xem phan tu o dinh ngan xep ma khong xoa
    public T peek() {
        return isEmpty() ? null : top.data;
    }
    // Lay va xoa phan tu cu nhat o day ngan xep khi vuot nguong bo nho lich su
    public T removeBottom() {
        if (isEmpty()) {
            return null;
        }
        T value = bottom.data;
        if (top == bottom) {
            top = bottom = null;
        } else {
            bottom = bottom.next;
            bottom.prev = null;
        }
        size--;
        return value;
    }

    // Xoa sach toan bo phan tu trong ngan xep
    public void clear() {
        top = bottom = null;
        size = 0;
    }

    // Kiem tra ngan xep co rong hay khong
    public boolean isEmpty() {
        return size == 0;
    }

    // Tra ve so phan tu hien tai
    public int size() {
        return size;
    }
}