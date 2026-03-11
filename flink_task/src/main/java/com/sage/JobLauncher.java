package com.sage;

import org.apache.flink.streaming.api.environment.StreamExecutionEnvironment;
import org.apache.flink.util.ParameterTool;

import lombok.extern.slf4j.Slf4j;

@Slf4j
public class JobLauncher {
	public static void main(String[] args) throws Exception {
		ParameterTool params = ParameterTool.fromArgs(args);
		log.info("params: {}", params.toMap());
		String job = params.get("job");

		final StreamExecutionEnvironment env =
			StreamExecutionEnvironment.getExecutionEnvironment();

		switch (job) {
			case "demo":
				System.out.println("Task demo");
				DemoJob.run(env);
				System.out.println("Task demo1");
				break;
			case "notification":
				break;
		}
	}

}
