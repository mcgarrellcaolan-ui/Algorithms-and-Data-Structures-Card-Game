// Queue ADT interface
public interface QueueInterface<T> {
    public void enqueue(T newEntry);   // add to the back
    public T dequeue();                // remove from the front
    public T getFront();               // look at the front without removing
    public boolean isEmpty();
    public void clear();
}
