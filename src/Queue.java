// Linked chain implementation of the Queue ADT (Week 3)
// front points to the first node, rear points to the last node.
// enqueue and dequeue are both O(1) because we never have to walk the chain.
// Used for the tournament: front two players play, winner goes to the rear.
public class Queue<T> implements QueueInterface<T> {
    private MyNode<T> front;
    private MyNode<T> rear;
    private int size;

    public Queue() {
        front = null;
        rear = null;
        size = 0;
    }

    // Add to the rear. O(1)
    public void enqueue(T newEntry) {
        MyNode<T> newNode = new MyNode<>(newEntry);
        if (isEmpty()) {
            front = newNode;
        } else {
            rear.setNext(newNode);
        }
        rear = newNode;
        size++;
    }

    // Remove from the front. O(1)
    public T dequeue() {
        if (isEmpty()) {
            throw new IllegalStateException("Queue is empty");
        }
        T data = front.getData();
        front = front.getNext();
        if (front == null) {
            rear = null;
        }
        size--;
        return data;
    }

    // Look at the front without removing it. O(1)
    public T getFront() {
        if (isEmpty()) {
            throw new IllegalStateException("Queue is empty");
        }
        return front.getData();
    }

    public boolean isEmpty() {
        return front == null;
    }

    public void clear() {
        front = null;
        rear = null;
        size = 0;
    }

    public int size() {
        return size;
    }
}