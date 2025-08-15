const {onDocumentWritten} = require("firebase-functions/v2/firestore");
const {initializeApp} = require("firebase-admin/app");
const {getFirestore} = require("firebase-admin/firestore");

initializeApp();

// Menambahkan .region("asia-southeast2") untuk menempatkan server di Jakarta
exports.aggregateReviews = onDocumentWritten(
    {
      document: "tempat/{tempatId}/ulasan/{ulasanId}",
      region: "asia-southeast2", // <-- LOKASI SERVER DITAMBAHKAN DI SINI
    },
    async (event) => {
      const tempatId = event.params.tempatId;
      const db = getFirestore();
      const tempatRef = db.collection("tempat").doc(tempatId);

      // Ambil semua ulasan untuk tempat ini
      const ulasanSnapshot = await tempatRef.collection("ulasan").get();

      const jumlahUlasan = ulasanSnapshot.size;
      let totalRating = 0;
      ulasanSnapshot.forEach((doc) => {
        totalRating += doc.data().rating;
      });

      // Pembulatan ke satu desimal
      const ratingRataRata = jumlahUlasan > 0 ?
        parseFloat((totalRating / jumlahUlasan).toFixed(1)) :
        0;

      // Update dokumen tempat utama
      return tempatRef.update({
        jumlahUlasan: jumlahUlasan,
        ratingRataRata: ratingRataRata,
      });
    });
