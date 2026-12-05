package fr.epi.stationmeteo.config;

import org.eclipse.paho.client.mqttv3.MqttConnectOptions;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.integration.channel.DirectChannel;
import org.springframework.integration.mqtt.core.DefaultMqttPahoClientFactory;
import org.springframework.integration.mqtt.core.MqttPahoClientFactory;
import org.springframework.integration.mqtt.inbound.MqttPahoMessageDrivenChannelAdapter;
import org.springframework.messaging.MessageChannel;

/**
 * Trois Beans relient le broker au code metier :
 * fabrique (options de connexion) -> adaptateur d'entree (s'abonne) -> canal (boite aux lettres).
 * Le listener (@ServiceActivator) lit ensuite le canal.
 */
@Configuration
public class MqttConfig {

    public static final String CANAL_MESURES = "mesuresChannel";

    private final MqttProperties mqttProperties;

    public MqttConfig(MqttProperties mqttProperties) {
        this.mqttProperties = mqttProperties;
    }

    @Bean
    public MqttPahoClientFactory mqttClientFactory() {
        DefaultMqttPahoClientFactory factory = new DefaultMqttPahoClientFactory();
        MqttConnectOptions options = new MqttConnectOptions();
        options.setCleanSession(true);
        options.setAutomaticReconnect(true);
        factory.setConnectionOptions(options);
        return factory;
    }

    @Bean
    public MessageChannel mesuresChannel() {
        return new DirectChannel();
    }

    @Bean
    public MqttPahoMessageDrivenChannelAdapter mesuresAdapter() {
        // Ordre exact du constructeur : URL, identifiant client, fabrique, puis le(s) topic(s)
        MqttPahoMessageDrivenChannelAdapter adapter = new MqttPahoMessageDrivenChannelAdapter(
                mqttProperties.getBrokerUrl(), mqttProperties.getClientId(),
                mqttClientFactory(), mqttProperties.getTopic());
        adapter.setCompletionTimeout(5000);
        adapter.setQos(mqttProperties.getQos());
        adapter.setOutputChannel(mesuresChannel());
        return adapter;
    }
}
