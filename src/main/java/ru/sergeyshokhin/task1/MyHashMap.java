package ru.sergeyshokhin.task1;

import java.util.HashMap;

public class MyHashMap <K, V> {

    private enum Action  {PUT, GET, REMOVE}

    private int size = 0;

    //lazy Initialization
    private Node<K,V>[] table;

    private final float LOAD_FACTOR = 0.75f;

    // через конструктор
    private  int capacity;

    private final static int MAX_CAPACITY = 1 << 30;
    private final static int MIN_CAPACITY = 1 << 4;

    static class Node<K,V> {
        private final K key;
        private V value;
        private Node<K,V> next;

        Node(K key, V value, Node<K,V> next) {
            this.key = key;
            this.value = value;
            this.next = next;
        }

        final K getKey() { return key; }
        final V getValue() { return value; }
        final Node<K,V> getNext() { return next; }

        final V setValue(V newValue) {
            V oldValue = value;
            value = newValue;
            return oldValue;
        }

        final void setNext(Node<K,V> next) {  this.next = next; }

        final int keyHash() {
            return key == null ? 0 : key.hashCode();
        }

        final boolean equalsKey(K key) {
            return this.key==null ? key==null : this.key.equals(key);
        }

        public final String toString() { return key + "=" + value; }


    }

    private int keyHash(K key) {
        return key==null ? 0 : key.hashCode();
    }

    public int size() {  return size;  }

    public boolean isEmpty() { return size == 0;  }

    public MyHashMap() {
        this(MIN_CAPACITY);
    }

    public MyHashMap(int capacity) {
        if (capacity >= MAX_CAPACITY) this.capacity = MAX_CAPACITY;
        else if (capacity > 16 ) this.capacity = capacity;
        else if (capacity >= 0) this.capacity = MIN_CAPACITY;
        else  throw new IllegalArgumentException("Illegal capacity: " + capacity);
    }

//   Throws:NullPointerException – if the specified map is null or if the store (table) is null
    public MyHashMap (MyHashMap <K, V> map) {
        this(map.table.length);
            this.table = createTable();
            addNodes (map.table);
    }



    // Returns the value to which the specified key is mapped, or null if this map contains no mapping for the key.
    public V get(K key) {
        if (table == null || isEmpty() ) return null;
        return execute (key, null, Action.GET);
    }

    //return the previous value associated with key, or null if there was no mapping for key or if the previous value was null.
    public V put(K key, V value) {
        if (table == null) table = createTable ();
        int oldSize = size();
        V result = execute (key, value, Action.PUT);
        if (oldSize != size() && capacity != MAX_CAPACITY && resizeCapacity ()) updateTable () ;
        return result;
    }

    //return the previous value associated with key, or null if there was no mapping for key or if the previous value was null.
    public V remove(K key) {
        if (table == null || isEmpty() ) return null;
        return execute (key, null, Action.REMOVE);
    }

    public void putAll(MyHashMap<K, V> map) {
        if (table == null) table = createTable();
        int oldSize = size();
        addNodes(map.table);
        if (oldSize != size() && capacity != MAX_CAPACITY && resizeCapacity ()) updateTable();
    }

    private V execute (K key, V value, Action action) {

        int newKeyHash = keyHash(key);
        int index = newKeyHash % capacity;
        Node <K, V> oldNode= table [index];
        if (oldNode == null ) {
            if (action == Action.GET || action == Action.REMOVE) return null;
            table [index] = newNode (key, value);
            size++;
            return value;
        } else {
            Node <K, V> preview= null;
            do {
                if (oldNode.keyHash() == newKeyHash && oldNode.equalsKey(key)) {
                    V result = oldNode.getValue();
                    if (action == Action.GET) return result;
                    if (action == Action.REMOVE) {
                        if (preview == null) table [index] = oldNode.getNext();
                        else preview.setNext (oldNode.getNext());
                        size--;
                        return result;
                    }
                    if (result == null ? value == null : result.equals(value)) return result;
                    else return oldNode.setValue (value);
                }
                if (oldNode.getNext() != null) {
                    preview = oldNode;
                    oldNode = oldNode.getNext();
                } else break;
            } while (true);
            if (action == Action.PUT) {
                oldNode.setNext(newNode (key, value));
                size++;
            }
            return null;
        }
    }

    private boolean resizeCapacity () {
        int requiredCapacity = size() ;
        if (requiredCapacity < 0 || requiredCapacity >=  MAX_CAPACITY) {
            capacity = MAX_CAPACITY;
            return true;
        }
        if ( requiredCapacity > table.length*LOAD_FACTOR ) {
            while (capacity*LOAD_FACTOR < requiredCapacity ) {
                capacity = capacity << 1;
                if (capacity > MAX_CAPACITY) {
                    capacity = MAX_CAPACITY;
                    return true;
                }
            }
            return true;
        }
        return false;
    }

    private Node<K,V>[] createTable () {
        return (Node<K,V>[]) new Node [capacity];
    }

    private Node<K,V> newNode (K key, V value) {
        return (Node<K,V>)new Node (key, value, null);
    }

    private void updateTable () {
        Node<K,V>[] oldTable = table;
        table = createTable();
        Node<K,V> current;
        Node<K,V> next;
        for (Node<K, V> node : oldTable) {
            if ((current = node) == null) continue;
            do {
                next = current.getNext();
                addNode(current, table);
                current = next;
            } while (current != null);
        }
    }

    private void addNode (Node<K,V> current, Node<K,V>[] newTable) {
        int keyHash = keyHash(current.getKey());
        int index = keyHash % capacity;
        Node<K,V> temp = newTable [index];

        current.setNext (temp);
        newTable [index] = current;
    }

    private void addNodes (Node<K,V>[] otherTable) {
        Node<K,V> current;
        for (Node<K, V> node : otherTable) {
            if ((current = node) == null) continue;
            do {
                execute(current.getKey(), current.getValue(), Action.PUT);
                current = current.getNext();
            } while (current != null) ;
        }
    }

    public String toString () {
        StringBuilder sb = new StringBuilder();
        sb.append ("MyHashMap: { ");
        Node<K,V> current;
        for (Node<K, V> node : table) {
            if ((current = node) == null) continue;
            do {
                sb.append("(");
                sb.append(current);
                sb.append("), ");
                current = current.getNext();
            }
            while (current != null) ;

        }
        sb.deleteCharAt(sb.length() - 2);
        sb.append("} ");
        return sb.toString();
    }
}
