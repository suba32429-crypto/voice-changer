import socket
import sounddevice as sd

PORT = 50005
RATE = 48000

def main():
    print("VOICE CHANGER — Windows receiver")
    devices = sd.query_devices()
    choices = []
    for i, d in enumerate(devices):
        if d["max_output_channels"] > 0:
            choices.append(i)
            print(f"[{i}] {d['name']}")
    try:
        index = int(input("Выбери устройство вывода (VB-CABLE: CABLE Input): "))
    except (ValueError, KeyboardInterrupt):
        print("Неверный выбор."); return
    if index not in choices:
        print("Это устройство не является выходом."); return
    sock = socket.socket(socket.AF_INET, socket.SOCK_DGRAM)
    sock.bind(("0.0.0.0", PORT))
    print(f"Ожидание звука на UDP {PORT}. Ctrl+C — выход.")
    stream = sd.RawOutputStream(samplerate=RATE, channels=1, dtype="int16", device=index, latency="low")
    stream.start()
    try:
        while True:
            data, _ = sock.recvfrom(8192)
            if data[:4] == b"VC01" and len(data) > 4:
                pcm = data[4:]
                if len(pcm) % 2: pcm = pcm[:-1]
                stream.write(pcm)
    except KeyboardInterrupt:
        pass
    finally:
        stream.stop(); stream.close(); sock.close()

if __name__ == "__main__":
    main()
