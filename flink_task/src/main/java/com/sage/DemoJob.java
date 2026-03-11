package com.sage;

import org.apache.flink.streaming.api.datastream.DataStream;
import org.apache.flink.streaming.api.environment.StreamExecutionEnvironment;

import com.sage.pojo.Person;

import lombok.extern.slf4j.Slf4j;

@Slf4j
public class DemoJob {
	public static void run(StreamExecutionEnvironment env) throws Exception {
		DataStream<Person> flintstones = env.fromData(
			new Person("Fred", 35),
			new Person("Wilma", 35),
			new Person("Pebbles", 2));

		flintstones
			.filter(person -> person.getAge() >= 18)
			.map(person -> {
				log.info(person.getName());
				return person;
			});

		env.execute("demo job 3");
	}
}
