import React, { useState } from 'react';
import {
  Image,
  ImageBackground,
  KeyboardAvoidingView,
  Platform,
  SafeAreaView,
  ScrollView,
  StatusBar,
  Text,
  TextInput,
  TouchableOpacity,
  View,
} from 'react-native';
import { styles } from '../theme';
import { RSJ_BUILDING_IMAGE, RSJ_LOGO_URI } from '../assets';

export default function LoginScreen({ onLogin }) {
  const [username, setUsername] = useState('Ners. Fitri Rahmadani, S.Kep');
  const [password, setPassword] = useState('password123');
  const [showPassword, setShowPassword] = useState(false);

  const handleManualLogin = () => {
    onLogin({
      name: username || 'Ners. Fitri Rahmadani, S.Kep',
      role: 'Perawat Pelaksana (Pegawai)',
      badge: 'Ners Rawat Inap',
      nip: '19890412 201402 2 003',
      roleType: 'pegawai',
    });
  };

  return (
    <SafeAreaView style={styles.appBackground}>
      <View style={styles.appContainer}>
        <StatusBar barStyle="light-content" />

        {/* Background Image (Gedung RSJ Tampan dengan efek Blur) */}
        <ImageBackground
          source={RSJ_BUILDING_IMAGE}
          blurRadius={Platform.OS === 'web' ? 8 : 10}
          style={styles.loginBackground}
          resizeMode="cover"
        >
          {/* Lapisan Gradient Tint Gelap & Transparan */}
          <View style={styles.loginBgOverlay} />

          {/* Logo RSJ Tampan Watermark Besar di Belakang Fitur Login */}
          <Image
            source={{ uri: RSJ_LOGO_URI }}
            style={styles.watermarkLogo}
            resizeMode="contain"
          />

          {/* ScrollView agar tidak terpotong di layar HP & tetap terpusat di layar besar */}
          <KeyboardAvoidingView
            behavior={Platform.OS === 'ios' ? 'padding' : undefined}
            style={{ flex: 1, width: '100%', zIndex: 10 }}
          >
            <ScrollView
              style={{ flex: 1, width: '100%' }}
              contentContainerStyle={{
                flexGrow: 1,
                justifyContent: 'center',
                alignItems: 'center',
                paddingVertical: 20,
                paddingHorizontal: 16,
              }}
              showsVerticalScrollIndicator={false}
              keyboardShouldPersistTaps="handled"
            >
              {/* Kartu Fitur Login dengan Efek Glassmorphism (Frosted Glass) */}
              <View style={styles.loginCardGlass}>
            {/* Header Logo Resmi RSJ Tampan */}
            <View style={styles.logoRow}>
              <View style={styles.logoBadge}>
                <Image
                  source={{ uri: RSJ_LOGO_URI }}
                  style={styles.logoImg}
                />
              </View>
              <View style={{ flex: 1 }}>
                <Text style={styles.logoTitle}>RS JIWA TAMPAN</Text>
                <Text style={styles.logoSub}>PEMERINTAH PROVINSI RIAU</Text>
              </View>
            </View>

            <Text style={styles.tagline}>
              Sistem Informasi &amp; Absensi Pegawai (SIAP){'\n'}
              Melayani dengan Sepenuh Hati &amp; Profesional
            </Text>

            <Text style={styles.loginTitle}>Masuk Kepegawaian</Text>

            {/* Input NIP / Nama */}
            <Text style={styles.label}>NIP / Nama Pegawai</Text>
            <View style={styles.inputWrap}>
              <TextInput
                style={styles.input}
                placeholder="Masukkan NIP atau Nama"
                placeholderTextColor="#94a3b8"
                value={username}
                onChangeText={setUsername}
              />
            </View>

            {/* Input Password */}
            <Text style={styles.label}>Kata Sandi</Text>
            <View style={styles.inputWrap}>
              <TextInput
                style={styles.input}
                placeholder="Kata sandi"
                placeholderTextColor="#94a3b8"
                secureTextEntry={!showPassword}
                value={password}
                onChangeText={setPassword}
              />
              <TouchableOpacity
                style={styles.eyeButton}
                onPress={() => setShowPassword(!showPassword)}
              >
                <Text style={{ fontSize: 11.5, fontWeight: '700', color: '#1565c0' }}>
                  {showPassword ? 'Sembunyikan' : 'Lihat'}
                </Text>
              </TouchableOpacity>
            </View>

            {/* Tombol Masuk */}
            <TouchableOpacity
              style={styles.loginButton}
              activeOpacity={0.8}
              onPress={handleManualLogin}
            >
              <Text style={styles.loginButtonText}>MASUK KE APLIKASI</Text>
            </TouchableOpacity>
              </View>
            </ScrollView>
          </KeyboardAvoidingView>
        </ImageBackground>
      </View>
    </SafeAreaView>
  );
}