package ar.uba.fi.tesis.lib.utils;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import javafx.concurrent.Task;

public class ThreadManager {

	public static void startThread(Task<Void> task) {
		int itemCount = 3;
		int availableProcessors =
		    Runtime.getRuntime().availableProcessors();
		
		if(availableProcessors > 1)
		    availableProcessors -= 1;
		final int threadCount =
		    Math.min(availableProcessors, itemCount);
		
		ExecutorService threadPool =
		    Executors.newFixedThreadPool(threadCount);
		threadPool.submit(task);
	}
}
